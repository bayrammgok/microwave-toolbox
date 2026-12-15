import numpy as np, matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from matplotlib.ticker import MaxNLocator
plt.rcParams.update({'font.size':11,'axes.spines.right':False,'axes.spines.top':False,'axes.edgecolor':'#a7b1bb','text.color':'#152e44','axes.labelcolor':'#304558','xtick.color':'#304558','ytick.color':'#304558'})
fig,(a,b)=plt.subplots(1,2,figsize=(11.5,5))
fig.subplots_adjust(top=.70,bottom=.21,left=.091,right=.97,wspace=.32)
fig.text(.04,.90,'Offset Tracking  |  Speed at a low-motion boundary',weight='bold',fontsize=18)
fig.text(.04,.82,'Bicubic interpolation     /     Original and revised outputs     /     40 px grid spacing',fontsize=11)
for ax,arr,title,lim in [(a,np.loadtxt('profile.csv',delimiter=',',skiprows=1),'Sentinel-1A   /   Iceland, 16-28 Aug 2024',(927,931)),(b,np.column_stack([np.loadtxt('raw2.csv',delimiter=',',skiprows=1),np.loadtxt('limited2.csv',delimiter=',',skiprows=1)[:,1]]),'Controlled front   /   Synthetic grid',(452,507))]:
 x,y,z=arr.T
 ax.set_title(title,loc='left',fontsize=12,pad=10,weight='bold')
 ax.axhline(0,color='#74818c',lw=1)
 ax.set_xlim(*lim)
 ax.set_xlabel('Image column (px)')
 ax.set_ylabel('Speed (mm/day)')
 ax.xaxis.set_major_locator(MaxNLocator(integer=True,nbins=5))
 ax.grid(axis='y',alpha=.18)
 for v,c,l,d in [(y,'#b74a16','Original','-'),(z,'#00638c','Revised','--')]:
  ax.plot(x,v*1000,color=c,label=l,ls=d,lw=2.4,marker='o' if ax==a else None,ms=5)
a.set_ylim(-.08,.41)
b.set_ylim(-31,39)
a.legend(frameon=False,fontsize=10)
fig.text(.04,.042,'Left: row 1169 of a 1536 x 1536 RTC subset. Only two pixels changed in this pair. Right: a stress test, not field data.',fontsize=10)
fig.savefig('speed-check.png',dpi=165)
fig.savefig('inspect.png',dpi=73)
