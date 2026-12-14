from pathlib import Path
root=Path(__file__).resolve().parents[3]
s=(root/'Assets/Scripts/IceWorld.cs').read_text().replace("bool ","boolean ").replace("string ","String ")
Path(__file__).with_name('IceWorld.java').write_text('package com.sijot.icemelt;\n'+s)
import shutil
for f in (root/'Assets/Resources/IceAudio').glob('*.wav'):
 shutil.copyfile(f,Path(__file__).parent/'res/raw'/f.name)
