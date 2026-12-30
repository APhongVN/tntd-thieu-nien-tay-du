#!/usr/bin/env python3
"""DDA raycast + image writer for the hub voxel grid (read-only, offline)."""
from __future__ import annotations

import math
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parent))
from voxel_grid import COLORS, DEFAULT, Grid, AIR
from region_probe import RegionWorld


def _ray_box(o, d, vox, lo, hi):
    bl = (vox[0] + lo[0], vox[1] + lo[1], vox[2] + lo[2])
    bh = (vox[0] + hi[0], vox[1] + hi[1], vox[2] + hi[2])
    tmin, tmax = -math.inf, math.inf
    axis, sign = -1, 0
    for a in range(3):
        da = d[a]
        if abs(da) < 1e-9:
            if o[a] < bl[a] or o[a] > bh[a]:
                return None
            continue
        t1 = (bl[a] - o[a]) / da
        t2 = (bh[a] - o[a]) / da
        s = -1
        if t1 > t2:
            t1, t2 = t2, t1
            s = 1
        if t1 > tmin:
            tmin, axis, sign = t1, a, s
        if t2 < tmax:
            tmax = t2
        if tmin > tmax:
            return None
    return tmin, tmax, axis, sign


def stair_boxes(face: str):
    boxes = [((0.0, 0.0, 0.0), (1.0, 0.5, 1.0))]
    if face == "north":
        boxes.append(((0.0, 0.5, 0.0), (1.0, 1.0, 0.5)))
    elif face == "south":
        boxes.append(((0.0, 0.5, 0.5), (1.0, 1.0, 1.0)))
    elif face == "east":
        boxes.append(((0.5, 0.5, 0.0), (1.0, 1.0, 1.0)))
    else:
        boxes.append(((0.0, 0.5, 0.0), (0.5, 1.0, 1.0)))
    return boxes


def raycast(grid: Grid, eye, target, width, height, fov=70.0, max_dist=95.0, max_steps=300):
    o = np.array(eye, dtype=np.float64)
    f = np.array(target, dtype=np.float64) - o
    f /= np.linalg.norm(f)
    r = np.cross(f, np.array([0.0, 1.0, 0.0]))
    if np.linalg.norm(r) < 1e-6:
        r = np.array([1.0, 0.0, 0.0])
    r /= np.linalg.norm(r)
    u = np.cross(r, f)

    xs = (np.arange(width) + 0.5) / width * 2.0 - 1.0
    ys = 1.0 - (np.arange(height) + 0.5) / height * 2.0
    xx, yy = np.meshgrid(xs, ys)
    tanf = math.tan(math.radians(fov) / 2.0)
    aspect = width / height
    dirs = (f[None, None, :] + (xx * tanf * aspect)[..., None] * r[None, None, :]
            + (yy * tanf)[..., None] * u[None, None, :]).reshape(-1, 3)
    dirs /= np.linalg.norm(dirs, axis=1, keepdims=True)
    n = dirs.shape[0]

    vox = np.tile(np.floor(o).astype(np.int64), (n, 1))
    step = np.where(dirs > 0, 1, -1).astype(np.int64)
    safe = np.where(np.abs(dirs) < 1e-9, 1e-9, dirs)
    tdelta = np.abs(1.0 / safe)
    tmax = (vox + (step > 0) - o) / safe
    t_enter = np.zeros(n)
    active = np.ones(n, dtype=bool)
    hit_t = np.full(n, np.inf)
    hit_id = np.zeros(n, dtype=np.int16)
    hit_axis = np.full(n, -1, dtype=np.int8)
    hit_dir = np.zeros(n, dtype=np.int8)
    hit_part = np.full(n, 2, dtype=np.int8)

    for _ in range(max_steps):
        if not active.any():
            break
        idx = np.nonzero(active)[0]
        vx, vy, vz = vox[idx, 0], vox[idx, 1], vox[idx, 2]
        inside = ((vx >= grid.x0) & (vx < grid.x0 + grid.nx)
                  & (vy >= grid.y0) & (vy < grid.y0 + grid.ny)
                  & (vz >= grid.z0) & (vz < grid.z0 + grid.nz))
        if not inside.any():
            active[idx] = False
            break
        inside_idx = idx[inside]
        sids = grid.ids[vox[inside_idx, 0] - grid.x0, vox[inside_idx, 1] - grid.y0,
                        vox[inside_idx, 2] - grid.z0]
        solid = sids != 0
        if solid.any():
            for i, sid in zip(inside_idx[solid], sids[solid]):
                if grid.names[sid] == "quartz_stairs":
                    best, part = math.inf, 0
                    for bi, (lo, hi) in enumerate(stair_boxes(grid.facing.get(int(sid), "north"))):
                        res = _ray_box(o, dirs[i], vox[i], lo, hi)
                        if res is not None and res[0] >= max(t_enter[i] - 1e-6, 0.0) and res[0] < best:
                            best, part = res[0], bi
                    if best < math.inf:
                        hit_t[i], hit_id[i], hit_part[i] = best, sid, part
                        active[i] = False
                else:
                    hit_t[i] = max(t_enter[i], 0.0)
                    hit_id[i] = sid
                    hit_part[i] = 2
                    active[i] = False
        rest = np.nonzero(active)[0]
        if rest.size == 0:
            break
        tm = tmax[rest]
        axis = np.argmin(tm, axis=1)
        rows = np.arange(rest.size)
        t_enter[rest] = tm[rows, axis]
        vox[rest, axis] += step[rest, axis]
        tmax[rest, axis] += tdelta[rest, axis]
        hit_axis[rest] = axis.astype(np.int8)
        hit_dir[rest] = step[rest, axis].astype(np.int8)
        far = t_enter[rest] > max_dist
        if far.any():
            active[rest[far]] = False

    img = np.zeros((n, 3), dtype=np.float32)
    img[:] = np.array([135.0, 175.0, 230.0])
    mask = np.isfinite(hit_t)
    colors = grid.rgb[hit_id[mask]]
    axis, sign, part = hit_axis[mask], hit_dir[mask], hit_part[mask]
    factor = np.where(axis == 1, 1.02, np.where(axis == 0, 0.86, 0.74)).astype(np.float32)
    factor = np.where((axis == 1) & (sign == -1), 1.06, factor)
    factor = np.where(part == 1, factor * 1.06, np.where(part == 0, factor * 0.86, factor))
    fog = np.clip(1.0 - hit_t[mask] / (max_dist * 1.25), 0.45, 1.0)
    img[mask] = np.clip(colors * (factor * fog)[:, None], 0, 255)
    return img.reshape(height, width, 3).astype(np.uint8)
