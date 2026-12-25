#!/usr/bin/env python3
"""Render PayMesh UI contact sheet mock with measured text (no overflow/clipping)."""
from PIL import Image, ImageDraw, ImageFont
from pathlib import Path
import textwrap

ROOT = Path(__file__).resolve().parents[1]
FONT = ROOT / "app/src/main/res/font"
OUT = Path.home() / "workspace/paymesh-ui-update-contact-sheet.png"
W, H = 1840, 1240
PW, PH, GAP, TOP = 420, 1080, 28, 24
RED = [(181,9,9),(229,34,10),(240,55,10),(255,90,10),(255,122,26),(255,180,92)]
INK=(17,17,17); WHITE=(255,255,255); GREY=(119,119,119); GREEN=(21,128,61)

def font(name,size): return ImageFont.truetype(str(FONT/name),size)
def F(size,bold=False,light=False):
    return font("inter_semibold.ttf" if bold else "inter_light.ttf" if light else "inter_regular.ttf",size)
def tw(d,t,f): return d.textbbox((0,0),t,font=f)[2]
def fit(d,t,maxw,size,bold=False,light=False):
    while size>10 and tw(d,t,F(size,bold,light))>maxw: size-=1
    return F(size,bold,light)
def wrap(d,t,f,maxw):
    words,lines,cur=t.split(),[],""
    for w in words:
        trial=(cur+" "+w).strip()
        if tw(d,trial,f)<=maxw or not cur: cur=trial
        else: lines.append(cur);cur=w
    if cur: lines.append(cur)
    return lines
def text(d,xy,t,f,fill=WHITE,anchor="la",spacing=4):
    d.multiline_text(xy,t,font=f,fill=fill,anchor=anchor,spacing=spacing)
def gradient(size,colors=RED):
    im=Image.new("RGB",size)
    px=im.load()
    for y in range(size[1]):
        pos=y/max(size[1]-1,1)*(len(colors)-1); i=min(int(pos),len(colors)-2); r=pos-i
        c=tuple(round(colors[i][k]+(colors[i+1][k]-colors[i][k])*r) for k in range(3))
        for x in range(size[0]): px[x,y]=c
    return im
def phone(bg):
    im=Image.new("RGBA",(PW,PH),(0,0,0,0))
    mask=Image.new("L",(PW,PH),0); ImageDraw.Draw(mask).rounded_rectangle([0,0,PW-1,PH-1],44,fill=255)
    im.paste(bg,(0,0),mask)
    d=ImageDraw.Draw(im); d.rounded_rectangle([1,1,PW-2,PH-2],44,outline=(30,30,30),width=3)
    return im,d
def pill(d,box,fill,outline=None,width=1): d.rounded_rectangle(box,min((box[3]-box[1])//2,30),fill=fill,outline=outline,width=width)
def segmented(d,x,y,w,labels):
    pill(d,[x,y,x+w,y+54],(238,104,72))
    half=w//2
    pill(d,[x+4,y+4,x+half-2,y+50],WHITE)
    for i,label in enumerate(labels):
        f=fit(d,label,half-28,20,bold=(i==0))
        text(d,(x+half*i+half//2,y+27),label,f,INK if i==0 else WHITE,"mm")

def home():
    im,d=phone(gradient((PW,PH))); x=28; w=PW-56
    text(d,(x,34),"PayMesh",F(34,True)); text(d,(x,76),"by Mousam Mohan",F(17),(255,224,214))
    for i,(ch,c) in enumerate(zip("KAS",[(255,180,92),(255,138,92),(122,46,31)])):
        cx=PW-142+i*34; d.ellipse([cx,34,cx+42,76],fill=c,outline=WHITE,width=2)
        text(d,(cx+21,55),ch,F(18,True),WHITE,"mm")
    d.ellipse([PW-72,34,PW-30,76],fill=(238,104,72)); text(d,(PW-51,55),"!",F(20,True),WHITE,"mm")
    segmented(d,x,104,w,["QR Pay","Phone Pay"])
    text(d,(x,190),"₹12,450",fit(d,"₹12,450",w,68,light=True))
    text(d,(x,272),"Total Bank-Confirmed",F(19),(255,235,228))
    pill(d,[x,302,x+178,338],(238,104,72)); text(d,(x+89,320),"+12.4% this month",F(16),WHITE,"mm")
    # scan glass
    d.rounded_rectangle([x,362,x+w,482],28,fill=(255,145,92),outline=(255,205,180),width=1)
    d.rounded_rectangle([x+18,390,x+86,458],20,fill=(255,165,112),outline=(255,215,195))
    text(d,(x+52,424),"QR",F(22,True),WHITE,"mm"); text(d,(x+104,388),"Scan & Pay",F(28,True))
    pill(d,[x+104,428,x+w-18,472],WHITE); text(d,(x+104+(w-122)//2,450),"Scan & Pay QR Code",fit(d,"Scan & Pay QR Code",w-150,19,True),INK,"mm")
    # black card
    d.rounded_rectangle([x,504,x+w,660],26,fill=(10,10,10))
    d.line([(x+w*0.48,660),(x+w*0.72,574),(x+w,536)],fill=(255,90,10),width=5)
    text(d,(x+22,526),"PayMesh Offline Card",F(24,True))
    d.rounded_rectangle([x+22,570,x+72,606],7,fill=(217,188,133)); text(d,(x+88,574),")))",F(24),WHITE)
    text(d,(x+22,620),"Mousam Mohan",F(19),(255,235,228))
    # quick actions equal quarters
    for i,label in enumerate(["Balance","Transfer","Queue","History"]):
        cx=x+w//8+i*(w//4); d.ellipse([cx-31,686,cx+31,748],fill=(255,178,118))
        text(d,(cx,717),label[0],F(22,True),WHITE,"mm"); text(d,(cx,764),label,fit(d,label,w//4-8,18),WHITE,"mm")
    # recent sheet fully inside
    d.rounded_rectangle([x,800,x+w,1048],32,fill=WHITE)
    text(d,(x+22,824),"Recent Payments",F(26,True),INK); text(d,(x+w-22,838),"See All",F(17),GREY,"ra")
    rows=[("Kunju's JamRolls","Bank-confirmed","₹425"),("Metro Transit","123PAY","₹60"),("Amma Provisions","QR","₹1,200")]
    for i,(name,sub,amt) in enumerate(rows):
        y=884+i*54
        d.ellipse([x+22,y,x+62,y+40],fill=(255,227,194)); text(d,(x+42,y+20),name[0],F(17,True),(240,55,10),"mm")
        text(d,(x+76,y-2),name,fit(d,name,190,19,True),INK); text(d,(x+76,y+24),sub,F(15),GREY)
        text(d,(x+w-22,y+12),amt,F(20,True),INK,"ra")
    return im

def tutorial():
    im,d=phone(gradient((PW,PH))); x=28; w=PW-56
    text(d,(x,34),"PayMesh",F(32,True)); text(d,(x,74),"by Mousam Mohan",F(16),(255,224,214))
    pill(d,[PW-188,36,PW-28,76],(255,145,92),outline=(255,205,180))
    text(d,(PW-108,56),"Step 1 of 6 · Tutorial",fit(d,"Step 1 of 6 · Tutorial",142,15),WHITE,"mm")
    y=118
    for line in wrap(d,"Pay without mobile data or internet.",F(40,True),w):
        text(d,(x,y),line,F(40,True)); y+=50
    # visual kept inside phone bounds
    d.rounded_rectangle([62,y+18,166,y+250],28,fill=(255,227,194),outline=INK,width=3)
    text(d,(114,y+134),")))",F(38,True),(240,55,10),"mm")
    d.rounded_rectangle([154,y+92,PW-42,y+232],20,fill=(10,10,10))
    d.rounded_rectangle([176,y+116,214,y+142],5,fill=(217,188,133))
    pill(d,[PW-132,y+112,PW-58,y+146],(90,90,90)); text(d,(PW-95,y+129),"Offline",F(14),WHITE,"mm")
    text(d,(176,y+162),"PayMesh Offline Card",fit(d,"PayMesh Offline Card",PW-240,19,True))
    text(d,(176,y+194),"Not a bank card",F(16),(205,205,205))
    y+=282
    facts=["No internet needed — uses 123PAY bank voice call","Optional bank SMS matching & offline encryption","₹4,999 safety cap per transaction"]
    for fact in facts:
        lines=wrap(d,fact,F(19),w-76); h=max(64,28+len(lines)*25)
        d.rounded_rectangle([x,y,x+w,y+h],20,fill=(255,145,92),outline=(255,205,180))
        text(d,(x+24,y+h//2),"✓",F(20,True),WHITE,"mm")
        text(d,(x+54,y+h//2),"\n".join(lines),F(19),WHITE,"lm",spacing=3); y+=h+14
    pill(d,[x,y+8,x+w,y+72],WHITE); text(d,(PW//2,y+40),"Get Started  →",F(22,True),INK,"mm")
    text(d,(PW//2,y+104),"Skip Tutorial",F(18),(255,235,228),"mm")
    for i in range(6):
        cx=PW//2-55+i*22; d.ellipse([cx-4,y+132,cx+4,y+140],fill=WHITE if i==0 else (255,205,180))
    return im

def analytics():
    bg=Image.new("RGB",(PW,PH),WHITE); bg.paste(gradient((PW,610)),(0,0)); im,d=phone(bg); x=28; w=PW-56
    text(d,(x,34),"Analytics",F(34,True)); segmented(d,x,92,w,["Confirmed","All payments"])
    text(d,(x,174),"₹1,842.56",fit(d,"₹1,842.56",w,62,light=True)); text(d,(x,250),"↗ +4.2% this month",F(19),(255,235,228))
    pill(d,[PW-190,292,PW-48,334],WHITE); text(d,(PW-119,313),"₹320.15 · Dec",F(17,True),INK,"mm")
    pts=[(x,486),(x+62,438),(x+124,466),(x+186,404),(x+248,430),(x+w-8,352)]
    d.polygon(pts+[(x+w-8,540),(x,540)],fill=(255,165,105)); d.line(pts,fill=WHITE,width=4,joint="curve")
    for px,py in pts: d.ellipse([px-6,py-6,px+6,py+6],fill=WHITE)
    for i,m in enumerate(["Jul","Aug","Sep","Oct","Nov","Dec"]):
        text(d,(x+i*(w-16)//5,556),m,F(16),WHITE,"ma")
    text(d,(x,642),"Category Breakdown",F(30,True),INK)
    rows=[("QR payments","123PAY · 8 payments","₹1,200"),("Phone payments","123PAY · 3 payments","₹642"),("Waiting on bank","Check before retry","1")]
    for i,(name,sub,amt) in enumerate(rows):
        y=706+i*104
        d.ellipse([x,y,x+54,y+54],fill=(255,227,194)); text(d,(x+27,y+27),name[0],F(20,True),(240,55,10),"mm")
        text(d,(x+72,y+2),name,fit(d,name,196,21,True),INK); text(d,(x+72,y+32),sub,fit(d,sub,196,16),GREY)
        text(d,(x+w,y+12),amt,F(22,True),INK,"ra")
        if i<2: d.line([(x,y+78),(x+w,y+78)],fill=(238,238,238),width=2)
    note="Local records only. Not income, not a bank balance."
    text(d,(x,1030),"\n".join(wrap(d,note,F(16),w)),F(16),GREY,"la",spacing=3)
    return im

def scanner():
    bg=Image.new("RGB",(PW,PH),WHITE); im,d=phone(bg); x=28; w=PW-56
    for bx,label in [(x,"←"),(PW-76,"○")]:
        d.rounded_rectangle([bx,28,bx+48,76],14,outline=(220,220,220),width=2); text(d,(bx+24,52),label,F(24,True),INK,"mm")
    title="PayMesh QR Scanner"; text(d,(PW//2,52),title,fit(d,title,PW-176,25,True),INK,"mm")
    d.rectangle([0,96,PW,164],fill=(42,26,8))
    banner="⚠ Offline Safety Cap: ₹4,999 max • 123PAY bank call after scan"
    text(d,(PW//2,130),"\n".join(wrap(d,banner,F(17,True),PW-44)),F(17,True),(255,180,92),"mm",spacing=3)
    d.rectangle([0,164,PW,700],fill=(10,10,10))
    fx0,fy0,fx1,fy1=58,226,PW-58,574; L=58
    for a in [((fx0,fy0+L),(fx0,fy0),(fx0+L,fy0)),((fx1-L,fy0),(fx1,fy0),(fx1,fy0+L)),((fx0,fy1-L),(fx0,fy1),(fx0+L,fy1)),((fx1-L,fy1),(fx1,fy1),(fx1,fy1-L))]:
        d.line(a,fill=(255,90,10),width=9,joint="curve")
    d.rounded_rectangle([104,262,PW-104,538],18,fill=WHITE)
    # deterministic QR-like blocks inside frame
    import random; random.seed(7)
    for r in range(12):
        for c in range(12):
            if random.random()<0.46:
                bx=124+c*15; by=282+r*19; d.rectangle([bx,by,bx+12,by+15],fill=INK)
    d.line([(fx0,400),(fx1,400)],fill=(255,59,10),width=5)
    text(d,(PW//2,632),"Align any UPI QR code to pay offline",fit(d,"Align any UPI QR code to pay offline",w,19),WHITE,"mm")
    d.rounded_rectangle([0,700,PW,PH],36,fill=WHITE)
    text(d,(PW//2,736),"Enter Amount",F(19),GREY,"mm"); text(d,(PW//2,796),"₹425.00",F(58,True),INK,"mm")
    payee="Payee: KUNJU'S JAMROLLS"; pw=min(w,tw(d,payee,F(17,True))+44)
    pill(d,[(PW-pw)//2,842,(PW+pw)//2,884],(245,245,245)); text(d,(PW//2,863),payee,fit(d,payee,pw-32,17,True),INK,"mm")
    d.rounded_rectangle([x,904,x+w,966],18,fill=INK); text(d,(PW//2,935),"Call 123PAY to Pay",F(21,True),WHITE,"mm")
    d.rounded_rectangle([x,982,x+w,1036],18,outline=(220,220,220),width=2); text(d,(PW//2,1009),"Import from Gallery",F(20,True),INK,"mm")
    return im

canvas=Image.new("RGB",(W,H),(238,238,238)); d=ImageDraw.Draw(canvas)
for i,(im,label) in enumerate(zip([home(),tutorial(),analytics(),scanner()],["1 Home","2 Tutorial","3 Analytics","4 Scanner"])):
    px=GAP+i*(PW+GAP); canvas.paste(im,(px,TOP),im)
    text(d,(px+PW//2,TOP+PH+58),label,F(30,True),INK,"mm")
OUT.parent.mkdir(parents=True,exist_ok=True); canvas.save(OUT)
print(OUT,canvas.size)
