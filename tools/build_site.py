#!/usr/bin/env python3
"""Builds the landing page in English and German: site/index.html and site/de/index.html."""
from pathlib import Path
SITE = Path(__file__).resolve().parent.parent / 'site'
MARK = '<svg viewBox="0 0 100 100" aria-hidden="true"><g fill="none" stroke="currentColor" stroke-width="10">' + ''.join(f'<path transform="rotate({a} 50 50)" d="M10 34V10H34"/>' for a in (0, 90, 180, 270)) + '</g><rect x="32" y="32" width="36" height="36" fill="currentColor"/></svg>'
T = {
'en': dict(up='', other='de/index.html', olang='de', oname='Deutsch', title='Spike projector tools', desc='Landing page for Spike, an app that remembers a projector\'s keystone correction for each place. Move a projector between three rooms, restore the picture, then download the app and set it up.',
 n2='Setup', h1='Every place remembers its picture', lead='Correct your projector once per place. When it comes back, press OK and the picture fits again.',
 move='Move the projector', ok='Press OK', state='Free and open source. For XGIMI projectors, tested on the G0035 with Android 14.', get='Download APK', src='Source on GitHub',
 rooms=['Bedroom', 'Living room', 'Kitchen'], crooked='%s: the picture is crooked.', fits='%s: picture restored.', aria='Illustration of a projector on a table throwing a picture onto a wall',
 shots=[('1-moved', 'Asks where it is', 'After a move, Spike opens with its best guess already selected.'), ('2-home', 'Brings the sound back too', 'Each place can remember its Bluetooth speaker.')],
 setup='Setup', set=[('Install the APK', 'Open it from a USB stick, or load it with a downloader app. Allow unknown apps when the projector asks.'), ('Switch on USB debugging', 'Press OK seven times on the build number, then find it in developer options. Only do this on a network you trust.'), ('Open Spike', 'Choose "Always allow" when the projector asks.'), ('Save your first place', 'Correct the picture, choose Save place and type a name.')], note='On a projector it doesn\'t know, Spike changes nothing. Places stay on the projector: no account, no ads, no analytics.',
 test='Help test Spike', testp='Have another XGIMI model, or found a bug? Join the group and tell us what works.', testb='Join the Google Group',
 don='Donate', donu='https://byphil.eu/donate?for=spike', foot='Spike is an independent app and is not affiliated with XGIMI.', priv='Privacy', imp='Imprint'),
'de': dict(up='../', other='../index.html', olang='en', oname='English', title='Spike Beamer-Tools', desc='Landingpage für Spike, eine App, die sich die Trapezkorrektur eines Projektors für jeden Ort merkt. Projektor zwischen drei Räumen umstellen, Bild wiederherstellen, dann App herunterladen und einrichten.',
 n2='Einrichtung', h1='Jeder Ort merkt sich sein Bild', lead='Korrigiere deinen Beamer einmal pro Ort. Steht er wieder da, drückst du OK und das Bild passt.',
 move='Beamer umstellen', ok='OK drücken', state='Kostenlos und Open Source. Für Beamer von XGIMI, getestet mit dem G0035 und Android 14.', get='APK herunterladen', src='Quellcode auf GitHub',
 rooms=['Schlafzimmer', 'Wohnzimmer', 'Küche'], crooked='%s: Das Bild ist schief.', fits='%s: Bild wiederhergestellt.', aria='Illustration: Ein Projektor auf einem Tisch wirft ein Bild an die Wand',
 shots=[('1-moved', 'Fragt, wo er steht', 'Nach dem Umstellen öffnet sich Spike, und der wahrscheinlichste Ort ist schon ausgewählt.'), ('2-home', 'Bringt auch den Ton zurück', 'Jeder Ort kann sich seinen Bluetooth-Lautsprecher merken.')],
 setup='Einrichtung', set=[('APK installieren', 'Öffne sie vom USB-Stick oder lade sie mit einer Downloader-App. Erlaube unbekannte Apps, wenn der Beamer fragt.'), ('USB-Debugging einschalten', 'Drücke siebenmal OK auf der Build-Nummer, dann findest du es in den Entwickleroptionen. Mach das nur in einem Netzwerk, dem du vertraust.'), ('Spike öffnen', 'Wähle „Immer zulassen“, wenn der Beamer fragt.'), ('Ersten Ort speichern', 'Korrigiere das Bild, wähle „Ort speichern“ und gib einen Namen ein.')], note='Auf einem unbekannten Beamer ändert Spike nichts. Deine Orte bleiben auf dem Beamer: kein Konto, keine Werbung, keine Analyse.',
 test='Hilf beim Testen', testp='Du hast ein anderes XGIMI-Modell oder einen Fehler gefunden? Komm in die Gruppe und erzähl, was klappt.', testb='Zur Google-Gruppe',
 don='Spenden', donu='https://byphil.eu/de/spenden?for=spike', foot='Spike ist eine unabhängige App und steht in keiner Verbindung zu XGIMI.', priv='Datenschutz', imp='Impressum')}
REPO = 'https://github.com/philffm/spike-projector'
GROUP = 'https://groups.google.com/g/spike-projector-tools'
JS = '''{const $=i=>document.getElementById(i),R=ROOMS,C=['#c9d8f4','#f3d5c6','#f1e1ab'],K=['#2f6be0','#ff6a4d','#e0a800'],goal=[[350,40],[860,40],[860,327],[350,327]],
bad=[[[372,86],[884,18],[838,366],[336,300]],[[330,18],[842,74],[880,300],[372,362]],[[384,58],[850,30],[872,352],[322,322]]],X=[110,190,60];
let i=0,q=bad[0],x=X[0],raf=0;const mix=(a,b,t)=>a+(b-a)*t;
function draw(){const p=(u,v)=>[0,1].map(k=>((1-u)*(1-v)*q[0][k]+u*(1-v)*q[1][k]+u*v*q[2][k]+(1-u)*v*q[3][k]).toFixed(1)).join(),P=(a,f)=>`<polygon points="${a.map(z=>p(...z)).join(' ')}" fill="${f}"/>`,
hill=(b,a,w,o)=>[...Array(25)].map((_,n)=>[n/24,b+a*Math.sin(n/24*w+o)]).concat([[1,1],[0,1]]),sun=[...Array(28)].map((_,n)=>[.68+.07*Math.cos(n*.2244),.36+.125*Math.sin(n*.2244)]);
$('scene').innerHTML=`<rect x="-3000" y="520" width="7000" height="300" fill="#17181a"/><polygon points="${goal.join(' ')}" fill="#fff" opacity=".45"/><polygon points="${x+78},372 ${p(0,0)} ${p(1,0)} ${p(1,1)} ${p(0,1)}" fill="#fff" opacity=".4"/>
${P([[0,0],[1,0],[1,1],[0,1]],'#ffe3c9')}${P(sun,'#ff6a4d')}${P(hill(.6,.07,7,.4),'#8fb4ff')}${P(hill(.75,.06,6,2.4),'#2f5fc4')}${P(hill(.88,.04,8,1),'#17181a')}
<g transform="translate(${x} 0)"><path d="M-70 418H170V434H-70z" fill="#ece8df"/><path d="M-54 434H154V530H-54z" fill="#d9d3c6"/><path d="M-54 434H-14V530H-54z" fill="#bfb8a8"/><path d="M6 450H140V486H6z" fill="#ece8df"/><circle cx="73" cy="468" r="5" fill="#17181a"/>
<rect x="8" y="336" width="92" height="80" rx="10" fill="#17181a"/><path d="M18 336h10v80H18a10 10 0 0 1-10-10v-60a10 10 0 0 1 10-10z" fill="#3a3c41"/><circle cx="74" cy="370" r="19" fill="#ece8df"/><circle cx="74" cy="370" r="12" fill="#17181a"/><circle cx="78" cy="366" r="4" fill="#ffe3c9"/>
<path d="M-8 432V421H14M116 432V421H94" fill="none" stroke="${K[i]}" stroke-width="8"/></g>`}
function go(to,nx){cancelAnimationFrame(raf);const a=q,x0=x,s=performance.now(),d=matchMedia('(prefers-reduced-motion:reduce)').matches?1:550;(function f(n){const t=Math.min(1,Math.max(0,(n-s)/d)),e=1-(1-t)**3;q=a.map((c,k)=>c.map((v,j)=>mix(v,to[k][j],e)));x=mix(x0,nx,e);draw();if(t<1)raf=requestAnimationFrame(f)})(s)}
const say=(m)=>$('say').textContent=m.replace('%s',R[i]);
$('move').onclick=()=>{i=(i+1)%3;document.documentElement.style.setProperty('--c',C[i]);go(bad[i],X[i]);say(CROOKED)};
$('ok').onclick=()=>{go(goal,X[i]);say(FITS)};draw();say(CROOKED)}'''
import json
def page(l, t):
    j = lambda v: json.dumps(v, ensure_ascii=False)
    js = JS.replace('ROOMS', j(t['rooms'])).replace('CROOKED', j(t['crooked'])).replace('FITS', j(t['fits']))
    links = f'<a class="btn main" href="{REPO}/releases/latest/download/spike.apk">{t["get"]}</a><a class="btn" href="{REPO}">{t["src"]}</a>'
    return f'''<!DOCTYPE html>
<html lang="{l}"><head><meta charset="utf-8"><title>{t['title']}</title><meta name="claude:search" content="{t['desc']}">
<meta name="description" content="{t['lead']}"><meta name="viewport" content="width=device-width,initial-scale=1">
<link rel="stylesheet" href="{t['up']}style.css"></head><body>
<header id="top"><nav class="w"><a class="brand" href="#top">{MARK}Spike</a><div><a href="#setup">{t['n2']}</a><a href="{REPO}">GitHub</a><a href="{t['other']}" hreflang="{t['olang']}" lang="{t['olang']}">{t['oname']}</a></div></nav>
<div class="w hero"><div><h1>{t['h1']}</h1><p>{t['lead']}</p><div class="row"><button id="move">{t['move']}</button><button id="ok">{t['ok']}</button></div><p id="say" role="status"></p><div class="row">{links}</div><p class="small">{t['state']}</p></div>
<svg id="scene" viewBox="0 0 900 560" role="img" aria-label="{t['aria']}"></svg></div></header>
<section class="w dark"><div class="g2">{''.join(f'<figure><img src="{t["up"]}img/screenshot-{f}.jpg" width="1920" height="1080" alt="{h}"><div><h3>{h}</h3><p>{p}</p></div></figure>' for f, h, p in t['shots'])}</div></section>
<section class="w" id="setup"><h2>{t['setup']}</h2><ol>{''.join(f'<li><h3>{h}</h3><p>{p}</p></li>' for h, p in t['set'])}</ol><p class="small note">{t['note']}</p></section>
<section class="w yellow" id="test"><h2>{t['test']}</h2><p>{t['testp']}</p><p><a class="btn main" href="{GROUP}">{t['testb']}</a></p></section>
<footer class="w dark small"><p>{t['foot']}</p><p><a href="{t['donu']}">{t['don']}</a> · <a href="privacy.html">{t['priv']}</a> · <a href="https://byphil.eu/terms.html#impressum">{t['imp']}</a></p></footer>
<script>{js}</script></body></html>
'''
def policy(l, t):
    import re, html
    out = []; items = []
    for b in (SITE.parent / ('play/PRIVACY.de.md' if l == 'de' else 'play/PRIVACY.md')).read_text(encoding='utf-8').strip().split('\n\n'):
        b = re.sub(r'\[([^\]]+)\]\(([^)]+)\)', r'<a href="\2">\1</a>', html.escape(b, quote=False))
        if b.startswith('## '): out.append(f'<h2>{b[3:]}</h2>')
        elif b.startswith('# '): head = b[2:]; out.append(f'<h1>{head}</h1>')
        elif b.startswith('- '): out.append('<ul>' + ''.join(f'<li>{x[2:]}</li>' for x in b.split('\n')) + '</ul>')
        else: out.append(f'<p>{b}</p>')
    return f'''<!DOCTYPE html>
<html lang="{l}"><head><meta charset="utf-8"><title>{head}</title><meta name="viewport" content="width=device-width,initial-scale=1"><link rel="stylesheet" href="{t['up']}style.css"></head><body>
<nav class="w"><a class="brand" href="index.html">{MARK}Spike</a><div><a href="{'../privacy.html' if l == 'de' else 'de/privacy.html'}" hreflang="{t['olang']}" lang="{t['olang']}">{t['oname']}</a></div></nav><main class="w policy">{''.join(out)}</main></body></html>
'''
for l, t in T.items():
    (SITE / ('de' if l == 'de' else '.')).mkdir(parents=True, exist_ok=True); (SITE / ('de/privacy.html' if l == 'de' else 'privacy.html')).write_text(policy(l, t), encoding='utf-8')
    out = SITE / ('de/index.html' if l == 'de' else 'index.html'); out.parent.mkdir(parents=True, exist_ok=True); out.write_text(page(l, t), encoding='utf-8')
