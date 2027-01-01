# -*- coding: utf-8 -*-
import io
p = 'PROJECTS/PhongWorld/src/main/java/vn/tntd/world/KyNgoService.java'
s = io.open(p, encoding='utf-8').read()
s = s.replace('        boolean herb = m == Material.GRASS || m == Material.TALL_GRASS || m == Material.FERN || m == Material.DANDELION || m == Material.POPPY;',
              '        String mn = m.name();\n        boolean herb = mn.equals("GRASS") || mn.equals("TALL_GRASS") || mn.equals("FERN") || mn.equals("LARGE_FERN") || mn.equals("DANDELION") || mn.equals("POPPY");')
s = s.replace('if (!chestBlock.getType().isAir() && chestBlock.getType() != Material.SHORT_GRASS && chestBlock.getType() != Material.TALL_GRASS) {',
              'if (!chestBlock.getType().isAir() && !chestBlock.getType().name().contains("GRASS")) {')
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('patched')
