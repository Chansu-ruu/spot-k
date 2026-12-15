from pathlib import Path
import importlib.util,tempfile
from pypdf import PdfReader
root=Path('docs').resolve();tmp=root/'.plan-render-tmp';tmp.mkdir(exist_ok=True);tempfile.tempdir=str(tmp)
p=Path(r'C:\Users\User\.codex\plugins\cache\openai-primary-runtime\documents\26.1029.11837\skills\documents\render_docx.py')
s=importlib.util.spec_from_file_location('renderer',p);m=importlib.util.module_from_spec(s);s.loader.exec_module(m)
for stem in ['케이스팟_기능명세서_v1.1_MLKit','케이스팟_Android_구현계획서_MLKit']:
 out=root/('.qa-'+stem);pdf=out/'render.pdf';m.convert_to_pdf=lambda *a,**kw:(str(pdf),'Microsoft Word fallback because LibreOffice is unavailable')
 pages=m.rasterize(str(root/(stem+'.docx')),str(out),100,False,False)
 print(stem,len(pages),'pages')
 for n,page in enumerate(PdfReader(str(pdf)).pages):
  lines=page.extract_text().splitlines();print(n+1,' / '.join(lines[2:4]))
