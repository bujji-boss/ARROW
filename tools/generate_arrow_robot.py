"""Original procedural ARROW robot mesh, matching the renderer's documented TOY1 binary layout."""
import math, struct
from pathlib import Path
vertices=[]; indices=[]; ranges=[]
SCALE=2.0
def v(p,n,paint):
    assert all(abs(c)<=SCALE for c in p)
    vertices.append((p,n,paint))
    return len(vertices)-1
def box(cx,cy,cz,hx,hy,hz,paint):
    # Six flat faces; all outward winding.
    pts=[(cx+i*hx,cy+j*hy,cz+k*hz) for i,j,k in ((-1,-1,-1),(1,-1,-1),(1,1,-1),(-1,1,-1),(-1,-1,1),(1,-1,1),(1,1,1),(-1,1,1))]
    for corners,n in (((0,3,2,1),(0,0,-1)),((4,5,6,7),(0,0,1)),((0,1,5,4),(0,-1,0)),((1,2,6,5),(1,0,0)),((2,3,7,6),(0,1,0)),((3,0,4,7),(-1,0,0))):
        a,b,c,d=[v(pts[i],n,paint) for i in corners]
        indices.extend((a,b,c,a,c,d))
def sphere(cx,cy,cz,rx,ry,rz,paint,lat=10,lon=16):
    start=len(vertices)
    for i in range(lat+1):
        phi=math.pi*i/lat
        for j in range(lon+1):
            t=2*math.pi*j/lon
            x=math.sin(phi)*math.cos(t);y=math.sin(phi)*math.sin(t);z=math.cos(phi)
            n=(x/rx,y/ry,z/rz);length=math.sqrt(sum(k*k for k in n))
            v((cx+x*rx,cy+y*ry,cz+z*rz),tuple(k/length for k in n),paint)
    for i in range(lat):
        for j in range(lon):
            a=start+i*(lon+1)+j;b=a+lon+1
            indices.extend((a,b,a+1,b,b+1,a+1))
def part(fn):
    first=len(indices);fn();ranges.append((first,len(indices)-first))
# Body: navy armour, white edge, central lime LED and compact boosters.
def body():
    box(0,0,0.57,.235,.19,.24,1)
    box(0,-.199,.58,.17,.025,.13,3)
    box(0,-.233,.58,.07,.014,.10,2)
    for side in [-1,1]:
        box(side*.31,.24,.52,.09,.10,.25,5)
        box(side*.31,.24,.35,.10,.11,.045,2)
part(body)
# Head: square robot head with softly rounded corners and dark front display.
def head():
    box(0,0,1.20,.31,.29,.245,3)
    box(0,-.300,1.17,.268,.043,.19,5)
    for s in [-1,1]: box(s*.332,0,1.20,.024,.10,.105,2)
part(head)
# Fin antenna instead of hair.
part(lambda: (box(0,.055,1.49,.075,.063,.045,1),box(0,.055,1.55,.025,.025,.05,2)))
# Hands are chunky robot grippers, feet are boots.
for _ in range(2): part(lambda: box(0,0,-.049,.093,.073,.108,3))
for _ in range(2): part(lambda: (box(0,-.075,.091,.11,.175,.091,5),box(0,-.085,.05,.118,.185,.024,2)))
part(lambda:sphere(0,0,0,1,1,1,3))
part(lambda:sphere(0,0,-.21,.09,.09,.33,2))
assert len(ranges)==9 and len(vertices)<65536
data=bytearray(struct.pack('<4sfiii',b'TOY1',SCALE,len(vertices),len(indices),len(ranges)))
for a,b in ranges:data.extend(struct.pack('<ii',a,b))
for p,n,m in vertices:
    data.extend(struct.pack('<hhhhbbbB',*(round(c/SCALE*32767) for c in p),m,*(round(c*127) for c in n),255))
for i in indices:data.extend(struct.pack('<H',i))
root=Path(__file__).resolve().parents[1]
(root/'app/src/main/assets/toy/pilot.bin').write_bytes(data)
assert len(data)==20+8*9+12*len(vertices)+2*len(indices)
print('ARROW mesh:',len(vertices),'vertices;',len(indices),'indices;',len(ranges),'rig parts')
