# -*- coding: utf-8 -*-
"""P48 batch26: Replace remaining /giatoc mentions with /tongmon in RankPerksHandler."""
import io
p = 'PROJECTS/PhongCore/core/src/main/java/vn/aphongvn/phong/core/RankPerksHandler.java'
s = io.open(p, encoding='utf-8').read()
s = s.replace('/giatoc', '/tongmon')
io.open(p, 'w', encoding='utf-8', newline='\n').write(s)
print('giatoc -> tongmon in RankPerksHandler:', s.count('/tongmon'))
