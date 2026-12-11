"""Maakt troop11.png: de Bijlwerper met de bijl in zijn hand i.p.v. een vliegende bijl.
Gebruik: python3 bijl_in_hand.py 75 0.77 0.30  (draaihoek, hand-x, hand-y als deel van het plaatje).
Het script verwacht een sprite()-functie die het Bijlwerper-plaatje uit era1.png knipt."""
import sys
import numpy as np
from PIL import Image, ImageDraw
from scipy import ndimage
from mock import sprite
ROT=float(sys.argv[1]); HX=float(sys.argv[2]); HY=float(sys.argv[3])
s=sprite(1,1); w,h=s.size
a=np.array(s)
# 1. de vliegende bijl apart knippen
box=(int(.76*w),0,w,int(.20*h))
axe=s.crop(box); aa=np.array(axe)
lab,n=ndimage.label(aa[:,:,3]>40); sizes=ndimage.sum(np.ones_like(lab),lab,range(1,n+1))
aa[:,:,3]=np.where(lab==np.argmax(sizes)+1,aa[:,:,3],0)
axe=Image.fromarray(aa); axe=axe.crop(axe.getbbox())
# 2. vliegende bijl en vegen weghalen
a[:int(.205*h),int(.56*w):,3]=0
a[:int(.235*h),int(.56*w):int(.68*w),3]=0   # restje veeg naast de arm
base=Image.fromarray(a)
# 3. bijl in de hand: draaien, steel door de vuist
ax=axe.rotate(ROT,expand=True,resample=Image.BICUBIC)
# handgreep = einde van de steel; na draaien zoeken we het onderste punt van de steel
al=np.array(ax)[:,:,3]; ys,xs=np.where(al>100)
i=np.argmax(ys); gx,gy=xs[i],ys[i]
hand=(int(HX*w),int(HY*h))
out=Image.new('RGBA',s.size,(0,0,0,0))
out.alpha_composite(ax,(hand[0]-gx,hand[1]-gy))   # bijl achter de vuist
out.alpha_composite(base)
# vuist er weer overheen zodat hij de steel vasthoudt
fist=s.crop((int(.69*w),int(.21*h),int(.82*w),int(.36*h)))
fa=np.array(fist); fa[:int(.205*h)-int(.21*h)+1,:,3]=fa[:int(.205*h)-int(.21*h)+1,:,3]
out.alpha_composite(fist,(int(.69*w),int(.21*h)))
out.save('gen/troop11.png')
bg=Image.new('RGBA',s.size,(60,130,170,255)); bg.alpha_composite(out); bg.save('bijl_new.png'); print(s.size, axe.size)
