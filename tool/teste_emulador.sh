#!/usr/bin/env bash
# Teste no emulador: instala, cria conta, passa a apresentação, confere pt-BR,
# área de doação (botão + QR Code), tema escuro e ausência de crash.
set -x
PKG=br.com.imperiodigital.estoqueemdia
APK=$(ls app/build/outputs/apk/release/*.apk | head -1)
adb install -r "$APK" || exit 11
adb shell cmd package resolve-activity --brief -a android.intent.action.MAIN -c android.intent.category.LAUNCHER $PKG | tee launcher.txt
grep -q "$PKG" launcher.txt || exit 12
adb shell monkey -p $PKG -c android.intent.category.LAUNCHER 1
sleep 12
adb shell pidof $PKG | tee pid.txt
test -s pid.txt || exit 13

cat > /tmp/tap.py <<'PY'
import re, subprocess, sys, time

def dump():
    subprocess.run(["adb", "shell", "uiautomator", "dump", "/sdcard/ui.xml"], capture_output=True)
    subprocess.run(["adb", "pull", "/sdcard/ui.xml", "ui-atual.xml"], capture_output=True)
    return open("ui-atual.xml", encoding="utf-8", errors="replace").read()

def textos(xml):
    return sorted(set(re.findall(r'(?:text|content-desc)="([^"]+)"', xml)))

def tap_texto(alvo, tentativas=6):
    for _ in range(tentativas):
        xml = dump()
        for m in re.finditer(r'<node[^>]*?(?:text|content-desc)="([^"]*)"[^>]*?bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', xml):
            if alvo.lower() in m.group(1).lower():
                x = (int(m.group(2)) + int(m.group(4))) // 2
                y = (int(m.group(3)) + int(m.group(5))) // 2
                subprocess.run(["adb", "shell", "input", "tap", str(x), str(y)])
                time.sleep(2)
                return True
        time.sleep(2)
    print("NAO ACHEI:", alvo)
    print("\n".join(textos(dump())))
    return False

def digitar(alvo_campo, texto):
    if not tap_texto(alvo_campo):
        return False
    time.sleep(1)
    subprocess.run(["adb", "shell", "input", "text", texto.replace(" ", "%s")])
    time.sleep(1)
    subprocess.run(["adb", "shell", "input", "keyevent", "66"])  # Enter/Next
    time.sleep(1)
    return True

def esperar(alvo, tentativas=8):
    for _ in range(tentativas):
        if any(alvo.lower() in t.lower() for t in textos(dump())):
            return True
        time.sleep(2)
    print("NAO APARECEU:", alvo)
    print("\n".join(textos(dump())))
    return False

cmd = sys.argv[1]
ok = {"tap": lambda: tap_texto(sys.argv[2]),
      "digitar": lambda: digitar(sys.argv[2], sys.argv[3]),
      "esperar": lambda: esperar(sys.argv[2])}[cmd]()
sys.exit(0 if ok else 1)
PY

# Tela inicial: criar conta em português, com a marca nova.
python3 /tmp/tap.py esperar "Estoque em Dia" || exit 20
adb exec-out screencap -p > tela-inicial-claro.png
adb shell uiautomator dump /sdcard/ui.xml && adb pull /sdcard/ui.xml ui-inicial.xml
grep -oE '(text|content-desc)="[^"]*"' ui-inicial.xml | sort -u | tee textos-inicial.txt
if grep -qiE 'Kwentaro|Create account|Sign in|Password|Username|Sari' textos-inicial.txt; then
  echo "TELA INICIAL AINDA COM TEXTO ANTIGO" | tee traducao.txt; exit 17
fi
grep -qi 'Crie sua conta' textos-inicial.txt || { echo "SEM PT-BR NA INICIAL"; exit 21; }

# Criar conta (offline) -> código de recuperação -> apresentação -> loja.
python3 /tmp/tap.py digitar "Seu nome" "Maria Teste" || exit 22
python3 /tmp/tap.py digitar "Nome de usuário" "maria" || exit 23
python3 /tmp/tap.py digitar "Senha" "senha123" || exit 24
python3 /tmp/tap.py digitar "Confirme a senha" "senha123" || exit 25
adb shell input keyevent 111  # fecha teclado
sleep 1
python3 /tmp/tap.py tap "Criar conta" || exit 26
python3 /tmp/tap.py esperar "Guarde seu código de recuperação" || exit 27
python3 /tmp/tap.py tap "Guardei, continuar" || exit 28
python3 /tmp/tap.py esperar "Venda em segundos" || exit 29
python3 /tmp/tap.py tap "Pular" || exit 30
# Depois de pular, cai na frente de caixa com produtos de exemplo em real.
python3 /tmp/tap.py esperar "Vender" || exit 31
sleep 3
adb exec-out screencap -p > tela-caixa.png
adb shell uiautomator dump /sdcard/ui.xml && adb pull /sdcard/ui.xml ui-caixa.xml
grep -oE '(text|content-desc)="[^"]*"' ui-caixa.xml | sort -u | tee textos-caixa.txt
grep -q 'R\$' textos-caixa.txt || { echo "SEM REAL NA FRENTE DE CAIXA"; exit 32; }
if grep -qiE 'Kwentaro|₱|Pandesal|Brewed' textos-caixa.txt; then
  echo "FRENTE DE CAIXA COM TEXTO ANTIGO"; exit 33
fi

# Resumo: logo Império Digital + área fixa de doação com botão e QR Code.
python3 /tmp/tap.py tap "Resumo" || exit 34
sleep 2
python3 /tmp/tap.py esperar "Império Digital" || exit 38
adb shell input swipe 540 1800 540 600 400
sleep 2
python3 /tmp/tap.py esperar "Apoiar o app" || exit 35
adb shell input swipe 540 1600 540 700 400
sleep 2
python3 /tmp/tap.py esperar "Doar na Doativa" || exit 37
adb exec-out screencap -p > tela-doacao.png
adb shell uiautomator dump /sdcard/ui.xml && adb pull /sdcard/ui.xml ui-doacao.xml
grep -oE '(text|content-desc)="[^"]*"' ui-doacao.xml | sort -u | tee textos-doacao.txt
grep -qi 'QR Code' textos-doacao.txt || { echo "SEM QR CODE DE DOACAO"; exit 36; }
grep -qi 'Doar na Doativa' textos-doacao.txt || { echo "SEM BOTAO DE DOACAO"; exit 37; }
echo "pt-BR, real e doacao conferidos" | tee traducao.txt

# Ajustes: tema claro/escuro/automático visível.
python3 /tmp/tap.py tap "Ajustes" || exit 39
sleep 2
adb shell input swipe 540 1800 540 700 400
sleep 1
python3 /tmp/tap.py esperar "Automático" || exit 40
adb exec-out screencap -p > tela-ajustes.png

adb shell dumpsys activity activities > activities.txt
grep -m2 -E "topResumedActivity|mResumedActivity" activities.txt | tee resumed.txt
grep -q "$PKG" resumed.txt || exit 14
adb logcat -d > logcat.txt
grep -iE "FATAL EXCEPTION" logcat.txt > crash.txt || true
test ! -s crash.txt || exit 15

# Tema escuro do sistema: reabre sem crash.
adb shell cmd uimode night yes
sleep 3
adb shell am force-stop $PKG
adb shell monkey -p $PKG -c android.intent.category.LAUNCHER 1
sleep 12
adb shell pidof $PKG || exit 16
adb exec-out screencap -p > tela-inicial-escuro.png
adb shell uiautomator dump /sdcard/ui.xml && adb pull /sdcard/ui.xml ui-escuro.xml
adb shell cmd uimode night no
echo "TESTE-EMULADOR-OK" | tee resultado.txt
