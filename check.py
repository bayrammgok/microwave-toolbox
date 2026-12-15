import numpy as np, json, hashlib, pathlib
for n in '840':
 meta=json.load(open(n+'.json'))
 assert meta["transform"]==[10,0,421850,0,-10,7125560,0,0,1]
 assert hashlib.sha256(pathlib.Path(n+'.bin').read_bytes()).hexdigest()==meta['sha256']
for k in '01':
 refs=[pathlib.Path(p+k+'.grid').read_bytes() for p in ['base','opt']]
 assert refs[0]==refs[1]
 g=np.frombuffer(refs[0],'>f8').reshape(38,38,3)
 assert (g[:,:,1:]!=-9999).all()
 a,c=[np.fromfile(p+k+'.bin','>f4').reshape(1536,1536) for p in ['base','opt']]
 assert np.isfinite(a).all() and np.array_equal(c,np.clip(a,0,5))
 print('pair',k,'negative before',np.sum(a<0),'after',np.sum(c<0),'final changes',np.sum(a!=c),'min before',a.min(),'max before',a.max())
 print('row col',np.argwhere(a!=c),'original',a[a!=c],'final',c[a!=c])
 if k=='1':
  np.savetxt('profile.csv',np.c_[np.arange(915,944),a[1169,915:944],c[1169,915:944]],delimiter=',',header='column,original,final',comments='')
