import sys
from PIL import Image
C=[[0,350,660,1120],[0,345,710,1138],[0,375,735,1190]]
base=sys.argv[1]
for e in range(3):
  im=Image.open(f'{base}/era{e}.png').convert('RGBA')
  a=im.split()[3].point(lambda v:255 if v>90 else 0)
  for i in range(3):
    bb=a.crop((C[e][i],0,C[e][i+1],im.height)).getbbox()
    c=im.crop((C[e][i]+bb[0],bb[1],C[e][i]+bb[2],bb[3]))
    c.save(f'/tmp/boats/orig{e}{i}.png')
