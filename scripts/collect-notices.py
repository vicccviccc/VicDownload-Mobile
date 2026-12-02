"""Collect upstream license/notice files from resolved runtime artifacts.
The report lists omissions for manual review. A successful run is not a compliance certification.
"""
import io
import pathlib
import re
import zipfile

base=pathlib.Path("app/src/main/assets/licenses")
target=base/"maven"
target.mkdir(parents=True,exist_ok=True)
report=[]
def collect(z,folder):
    count=0
    for name in z.namelist():
        p=pathlib.PurePosixPath(name)
        if name.endswith("/") or p.is_absolute() or ".." in p.parts:
            continue
        if re.match(r"(?i)^(license|notice|copying|copyright|authors)([._-].*|$)",p.name):
            dest=folder.joinpath(*p.parts)
            dest.parent.mkdir(parents=True,exist_ok=True)
            dest.write_bytes(z.read(name));count+=1
        elif p.suffix==".jar":
            with zipfile.ZipFile(io.BytesIO(z.read(name))) as nested:
                count+=collect(nested,folder/(p.name+"-contents"))
    return count
for line in pathlib.Path("app/build/reports/runtime-artifacts.tsv").read_text().splitlines():
    coord,filename=line.split("\t",1)
    path=pathlib.Path(filename)
    if not zipfile.is_zipfile(path):
        report.append(coord+" — inspect manually (not a ZIP artifact)")
        continue
    with zipfile.ZipFile(path) as z:
        count=collect(z,target/coord.replace(":","_"))
    report.append(coord+" — "+str(count)+" license/notice files"+(" (manual review required)" if not count else ""))
(base/"Maven-inventory.txt").write_text("\n".join(report)+"\n",encoding="utf-8")
