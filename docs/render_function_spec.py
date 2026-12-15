from pathlib import Path
import importlib.util,tempfile
root=Path(__file__).resolve().parent
(root/'.spec-render'/'tmp').mkdir(parents=True,exist_ok=True)
tempfile.tempdir=str(root/'.spec-render'/'tmp')
p=Path(r'C:\Users\User\.codex\plugins\cache\openai-primary-runtime\documents\26.1029.11837\skills\documents\render_docx.py')
spec=importlib.util.spec_from_file_location('render_docx',p);renderer=importlib.util.module_from_spec(spec);spec.loader.exec_module(renderer)
renderer.convert_to_pdf=lambda *args,**kwargs:(str(root/'.spec-render'/'spec.pdf'),'Converted by installed Microsoft Word because LibreOffice is unavailable')
print(len(renderer.rasterize(str(root/'케이스팟_기능명세서.docx'),str(root/'.spec-render'),100,False,False)),'pages rendered')
