import io
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/PhongCore.java'
s = io.open(p, encoding='utf-8').read()
s = s.replace('            World hub = Bukkit.getWorld("world_hub");', '            org.bukkit.World hub = Bukkit.getWorld("world_hub");')
s = s.replace('            Location arena = hub.getSpawnLocation();', '            org.bukkit.Location arena = hub.getSpawnLocation();')
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('fixed World/Location fully qualified')
