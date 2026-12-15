"""Retrieve the exact three Copernicus Sentinel-1 RTC windows. No credentials stored."""
from pathlib import Path
import hashlib, json, requests, rasterio
from rasterio.windows import Window
r=requests.get("https://planetarycomputer.microsoft.com/api/sas/v1/token/sentinel1euwestrtc/sentinel1-grd-rtc", timeout=30)
r.raise_for_status()
with rasterio.Env(GDAL_DISABLE_READDIR_ON_OPEN='EMPTY_DIR',CPL_VSIL_CURL_ALLOWED_EXTENSIONS='.tiff'):
    for n in '840':
        meta=json.loads(Path(n+'.json').read_text())
        w=Window(*meta['window'])
        with rasterio.open(meta['href']+'?'+r.json()['token']) as d:
            assert d.crs.to_epsg()==32628 and list(d.window_transform(w))==meta['transform']
            data=d.read(1,window=w).astype('>f4').tobytes()
        assert hashlib.sha256(data).hexdigest()==meta['sha256']
        Path(n+'.bin').write_bytes(data)
        print(meta['id'],len(data))
