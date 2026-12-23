#!/usr/bin/env python3
"""python3 magazine/alleger.py <fichier.pdf> : passe en JPEG les images que Chromium laisse sans compression (ombres, découpes, grains).
Les masques de transparence, les textes et les tracés ne changent pas. Le PDF du A1 passe ainsi de 35 à 14 Mo."""
import io, sys
from PIL import Image
from pypdf import PdfWriter
from pypdf.generic import NameObject, StreamObject

def alleger(chemin):
    w = PdfWriter(clone_from=chemin)
    for o in w._objects:
        if not isinstance(o, StreamObject) or o.get('/Subtype') != '/Image' or o.get('/Filter') != '/FlateDecode': continue
        if o.get('/ColorSpace') != '/DeviceRGB' or o.get('/BitsPerComponent') != 8 or len(o._data) < 40_000: continue
        im = Image.frombytes('RGB', (o['/Width'], o['/Height']), o.get_data())
        j = io.BytesIO(); im.save(j, 'JPEG', quality=76, optimize=True)
        if j.tell() >= len(o._data): continue
        o._data = j.getvalue(); o[NameObject('/Filter')] = NameObject('/DCTDecode'); o.pop('/DecodeParms', None)
        if hasattr(o, 'decoded_self'): o.decoded_self = None
    w.compress_identical_objects(remove_duplicates=True, remove_unreferenced=False)
    w.write(chemin)
if __name__ == '__main__':
    for f in sys.argv[1:]: alleger(f)
