"""Build the separate API-16 instrumentation APK; never changes product sources."""
from pathlib import Path
import argparse,os,subprocess,tempfile,shutil,zipfile

parser=argparse.ArgumentParser()
parser.add_argument('--sdk',default=os.environ.get('ANDROID_HOME','E:/SDK'))
parser.add_argument('--jdk',default=os.environ.get('JAVA_HOME','C:/Program Files/Android/Android Studio/jbr'))
parser.add_argument('--platform',default='android-35')
parser.add_argument('--build-tools',default='35.0.0')
args=parser.parse_args()
repo=Path(__file__).resolve().parents[1];sdk=Path(args.sdk);jdk=Path(args.jdk)/'bin';bt=sdk/'build-tools'/args.build_tools
android=sdk/'platforms'/args.platform/'android.jar';app=repo/'build/classes.jar'
key=repo/'signing/prototype.keystore'
for required in [android,app,key]:
 if not required.is_file():raise RuntimeError('Required existing file missing: '+str(required))
out=repo/'build/test-suite';out.mkdir(parents=True,exist_ok=True)
stage=Path(tempfile.mkdtemp(prefix='ouya-test-suite-'));classes=stage/'classes';classes.mkdir();dex=stage/'dex';dex.mkdir()
for original,name in [(android,'android.jar'),(app,'app.jar'),(repo/'libs/public-tls-1.86.jar','tls.jar')]:shutil.copyfile(original,stage/name)
sources=[];instruments=[]
for original in (repo/'tests').glob('*.java'):
 source=original.read_text(encoding='utf-8')
 if 'extends Instrumentation' in source:instruments.append(original.stem)
 # Standalone legacy runners exit their VM. Only temporary instrumentation copies
 # return instead, so wrappers can run all assertions. Repository files stay intact.
 target=stage/original.name;target.write_text(source.replace('System.exit(0);','return;'),encoding='utf-8');sources.append(target)
def run(command,label):
 result=subprocess.run([str(x) for x in command],capture_output=True)
 (out/(label+'.log')).write_bytes(result.stdout+result.stderr)
 if result.returncode:raise RuntimeError(label+' failed; see '+str(out/(label+'.log')))
run([jdk/'javac.exe','-encoding','UTF-8','-source','8','-target','8','-classpath',str(stage/'*'),'-d',classes,*sources],'compile')
compiled=list(classes.rglob('*.class'))
if not compiled:raise RuntimeError('Compiler produced no test classes')
jar=stage/'tests.jar'
with zipfile.ZipFile(jar,'w',zipfile.ZIP_DEFLATED) as z:
 for file in compiled:z.write(file,file.relative_to(classes))
run([jdk/'java.exe','-cp',bt/'lib/d8.jar','com.android.tools.r8.D8','--min-api','16','--lib',android,'--classpath',app,'--output',dex,jar],'dex')
entries=''.join('<instrumentation android:name="org.ouyalibre.tv.'+name+'" android:targetPackage="org.ouyalibre.tv"/>' for name in instruments)
manifest=stage/'AndroidManifest.xml';manifest.write_text('<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="org.ouyalibre.tv.bench010.tests"><uses-sdk android:minSdkVersion="16" android:targetSdkVersion="16"/><application/>'+entries+'</manifest>',encoding='utf-8')
run([bt/'aapt.exe','package','-f','-M',manifest,'-I',android,'-F',out/'unsigned.apk'],'package')
with zipfile.ZipFile(out/'unsigned.apk','a',zipfile.ZIP_DEFLATED) as z:z.write(dex/'classes.dex','classes.dex')
run([bt/'zipalign.exe','-f','4',out/'unsigned.apk',out/'aligned.apk'],'align')
password=os.environ.get('OUYALIBRE_KEYSTORE_PASSWORD','android');keypass=os.environ.get('OUYALIBRE_KEY_PASSWORD',password)
run([jdk/'java.exe','-jar',bt/'lib/apksigner.jar','sign','--ks',key,'--ks-pass','pass:'+password,'--key-pass','pass:'+keypass,'--min-sdk-version','16','--v1-signing-enabled','true','--out',out/'test.apk',out/'aligned.apk'],'sign')
run([jdk/'java.exe','-jar',bt/'lib/apksigner.jar','verify','--min-sdk-version','16',out/'test.apk'],'verify')
print('Built separate instrumentation APK:',out/'test.apk')
