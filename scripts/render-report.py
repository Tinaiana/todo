from pathlib import Path
import fitz
import re
from PIL import Image
p=(Path(__file__).resolve().parents[1] / 'docs')
s=(p/'report.html').read_text()
archive=fitz.Archive([str(p),'/usr/share/fonts/truetype/noto','/usr/share/fonts/truetype/dejavu'])
css='''@font-face {font-family: Fa;src:url(NotoSansArabic-Regular.ttf);}
@font-face {font-family: Fa;src:url(NotoSansArabic-Bold.ttf);font-weight:bold;}
@font-face {font-family: En;src:url(DejaVuSans.ttf);}
body {font-family:Fa;font-size:11.5pt;line-height:1.6;color:#263d50;direction:rtl;text-align:left;}
h1,h2,h3 {font-family:Fa;line-height:1.35;color:#173c54;margin:0 0 9pt;}
h1 {font-size:31pt;} h2 {font-size:19pt;} h3 {font-size:13pt;}
p{margin:0 0 8pt;} .en,pre{font-family:En;direction:ltr;} .small{font-size:10pt;} .kicker{color:#167d80;font-size:14pt;font-weight:bold;}
.note {background-color:#e9f4f4;border-right:3pt solid #167d80;padding:7pt;margin:8pt 0;font-size:10.5pt;}
table{width:100%;border-collapse:collapse;font-size:9.7pt;line-height:1.5;margin:6pt 0;} th{background-color:#e2edf4;color:#173c54;padding:5pt;border:1px solid #c2d3dd;}td{border:1px solid #d5e1e8;padding:5pt;vertical-align:top;} .story {margin-bottom:12pt;} .story p{font-size:10pt;margin:1pt 0 4pt;} .story h3{margin:0 0 2pt;}
.caption{font-size:9pt;color:#607687;text-align:center;} img{display:block;} pre{background:#eef4f8;font-size:9.5pt;text-align:left;} .muted{color:#607687;} p,h1,h2,h3,li{text-align:left;} .caption{text-align:center;} th,td{text-align:left;} pre{text-align:left;}
'''
doc=fitz.open()
for i,section in enumerate(re.findall(r'<section class="page">(.*?)</section>',s,re.S),1):
 section=re.sub(r'<div class="top">.*?</div>','',section,flags=re.S)
 section=re.sub(r'<div class="footer">.*?</div>','',section,flags=re.S)
 def replace_img(m):
  src=Path(m.group(1)).with_suffix('.png');w,h=Image.open(p/src).size
  maxh=float(m.group(2))*2.835
  ww=min(485,maxh*w/h);hh=ww*h/w
  return f'<div style="text-align:center;margin:3pt 0 5pt"><img src="{src}" width="{round(ww)}" height="{round(hh)}"></div>'
 section=re.sub(r'<img class="figure" src="([^"]+)" style="height:([0-9.]+)mm" alt="[^"]+">',replace_img,section)
 if i==1:
  section=section.replace('<div class="cover">','<div class="cover" style="margin-top:105pt">').replace('<div class="line"></div>','').replace('<div class="meta">','<div class="meta" style="margin-top:22pt">')
 content='<div dir="rtl" style="text-align:left">'+section+'</div>'
 page=doc.new_page(width=595.28,height=841.89)
 page.draw_line((46,49),(549,49),color=(.77,.84,.88),width=.7)
 page.draw_line((46,795),(549,795),color=(.77,.84,.88),width=.7)
 page.insert_htmlbox((46,18,549,48),'<p dir="rtl" style="font-family:Fa;font-size:9pt;color:#557184;text-align:left">دانشکده ریاضی و علوم کامپیوتر | اصول طراحی نرم‌افزار</p>',css=css,archive=archive)
 page.insert_htmlbox((160,801,549,827),f'<p dir="rtl" style="font-family:Fa;font-size:9pt;color:#557184;text-align:left">تینا شاکریان | 40213420</p>',css=css,archive=archive)
 page.insert_text((46,815),f'{i:02}',fontsize=9,color=(.3,.4,.5))
 spare,scale=page.insert_htmlbox((46,62,549,786),content,css=css,archive=archive,scale_low=.5)
 print(i,round(spare,2),round(scale,3))
doc.subset_fonts()
doc.save(p/'report.pdf',garbage=4,deflate=True,use_objstms=1)
