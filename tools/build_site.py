#!/usr/bin/env python3
"""Builds the landing page in English and German: site/index.html and site/de/index.html."""
from pathlib import Path
SITE = Path(__file__).resolve().parent.parent / 'site'
MARK = '<svg viewBox="0 0 100 100" aria-hidden="true"><g fill="none" stroke="currentColor" stroke-width="10">' + ''.join(f'<path transform="rotate({a} 50 50)" d="M10 34V10H34"/>' for a in (0, 90, 180, 270)) + '</g><rect x="32" y="32" width="36" height="36" fill="currentColor"/></svg>'
T = {
'en': dict(up='', other='de/index.html', olang='de', oname='Deutsch', title='Spike projector tools', desc='Landing page for Spike, an app that remembers a projector\'s keystone correction for each place. Try moving a projector between three rooms and restoring the picture, then read what it does and how to set it up. Bold tape colours on a paper ground.',
 n1='What it does', n2='Setup', h1='Every place remembers its picture', lead='Correct your projector once per place. When it comes back, press OK and the picture fits again.',
 move='Move the projector', ok='Press OK', state='Projector tools · free and open source · first for XGIMI, tested on the G0035', get='Download Spike', getn='APK for Android TV projectors. The source code is on <a href="https://github.com/philffm/spike-projector">GitHub</a>.',
 rooms=['Bedroom', 'Living room', 'Kitchen'], crooked='%s: the picture is crooked.', fits='%s: picture restored.', aria='Illustration of a projector on a table throwing a picture onto a wall',
 how='Correct once per place', steps=[('Correct', 'Line the picture up by hand, one last time.'), ('Save', 'Give the place a name. It gets its own colour and icon, so a strip of tape can mark where the projector stands.'), ('Return', 'Put the projector back on its mark, choose the place and press OK.')],
 feat='It notices when you move it', shots=[('1-moved', 'Asks where it is', 'After a move, Spike opens with its best guess already selected.'), ('2-home', 'Brings the sound back too', 'Each place can remember its Bluetooth speaker.'), ('5-fix', 'Automatic, manual, undo', 'Start XGIMI\'s own correction from the same screen, and take it back if it misses.'), ('3-plan', 'A floor plan, if you want one', 'Handy with many places. You never have to set it up.')], shotnote='The real app, with sample places and speakers.',
 know='How it knows where it is', knowp=[('Wi-Fi strength', 'Your Wi-Fi signals differ from room to room.'), ('Tilt', 'Separates two positions in the same room.'), ('You', 'Every place you confirm makes the next guess better. When unsure, it asks.')],
 setup='Set up once, in four steps', setp='You can install Spike first. It needs USB debugging before it can change the picture.', set=[('Unlock developer options', 'Open the projector\'s device information and press OK seven times on the build number.'), ('Switch on USB debugging', 'You find it in the new developer options menu. Only do this on a network you trust.'), ('Open Spike and allow access', 'Choose "Always allow" when the projector asks.'), ('Save your first place', 'Correct the picture, choose Save place and type a name.')],
 limits='Good to know', lim=[('The spot matters', 'A preset fits when the projector returns to almost the same position and angle.'), ('XGIMI first', 'Tested on the G0035 with Android 14. Support for other brands is built as add-on drivers. On a projector it doesn\'t know, Spike changes nothing.'), ('Stays at home', 'Places are stored on the projector. No account, no ads, no analytics.')],
 don='Support Spike', donp='If Spike saves you a few trips through the keystone menu, you can chip in with an amount you choose. You pay at Stripe, through byphil.eu.', donb='Choose an amount', donu='https://byphil.eu/donate?for=spike', donq='donate-qr.svg', dona='QR code for byphil.eu/donate?for=spike', foot='Spike is an independent app and is not affiliated with XGIMI.', sib='From the maker of Velin Ride', priv='Privacy', imp='Imprint'),
'de': dict(up='../', other='../index.html', olang='en', oname='English', title='Spike Beamer-Tools', desc='Landingpage für Spike, eine App, die sich die Trapezkorrektur eines Projektors für jeden Ort merkt. Man kann einen Projektor zwischen drei Räumen umstellen und das Bild wiederherstellen und liest, was die App kann und wie man sie einrichtet. Kräftige Klebeband-Farben auf Papiergrund.',
 n1='Funktionen', n2='Einrichtung', h1='Jeder Ort merkt sich sein Bild', lead='Korrigiere deinen Beamer einmal pro Ort. Steht er wieder da, drückst du OK und das Bild passt.',
 move='Beamer umstellen', ok='OK drücken', state='Beamer-Tools · kostenlos und Open Source · zuerst für XGIMI, getestet mit dem G0035', get='Spike herunterladen', getn='APK für Projektoren mit Android TV. Der Quellcode liegt auf <a href="https://github.com/philffm/spike-projector">GitHub</a>.',
 rooms=['Schlafzimmer', 'Wohnzimmer', 'Küche'], crooked='%s: Das Bild ist schief.', fits='%s: Bild wiederhergestellt.', aria='Illustration: Ein Projektor auf einem Tisch wirft ein Bild an die Wand',
 how='Einmal pro Ort korrigieren', steps=[('Korrigieren', 'Richte das Bild ein letztes Mal von Hand aus.'), ('Speichern', 'Gib dem Ort einen Namen. Er bekommt eine eigene Farbe und ein Icon, und ein Streifen Klebeband markiert, wo der Beamer steht.'), ('Zurückstellen', 'Stell den Beamer auf seine Markierung, wähle den Ort und drücke OK.')],
 feat='Spike merkt, wenn du den Beamer bewegst', shots=[('1-moved', 'Fragt, wo er steht', 'Nach dem Umstellen öffnet sich Spike, und der wahrscheinlichste Ort ist schon ausgewählt.'), ('2-home', 'Bringt auch den Ton zurück', 'Jeder Ort kann sich seinen Bluetooth-Lautsprecher merken.'), ('5-fix', 'Automatisch, manuell, rückgängig', 'Starte die Korrektur von XGIMI im selben Bildschirm und nimm sie zurück, wenn sie danebenliegt.'), ('3-plan', 'Ein Grundriss, wenn du magst', 'Praktisch bei vielen Orten. Einrichten musst du ihn nicht.')], shotnote='Die echte App mit Beispielorten, hier auf Englisch. Die App gibt es auch auf Deutsch.',
 know='Woran Spike den Ort erkennt', knowp=[('WLAN-Stärke', 'Deine WLAN-Sender kommen in jedem Raum unterschiedlich stark an.'), ('Neigung', 'Unterscheidet zwei Positionen im selben Raum.'), ('Du', 'Jeder bestätigte Ort macht den nächsten Vorschlag besser. Im Zweifel fragt Spike nach.')],
 setup='Einmal einrichten, in vier Schritten', setp='Du kannst Spike zuerst installieren. Um das Bild zu ändern, braucht die App USB-Debugging.', set=[('Entwickleroptionen freischalten', 'Öffne die Geräteinformationen des Projektors und drücke siebenmal OK auf der Build-Nummer.'), ('USB-Debugging einschalten', 'Du findest es im neuen Menü Entwickleroptionen. Mach das nur in einem Netzwerk, dem du vertraust.'), ('Spike öffnen und Zugriff erlauben', 'Wähle „Immer zulassen“, wenn der Projektor fragt.'), ('Ersten Ort speichern', 'Korrigiere das Bild, wähle „Ort speichern“ und gib einen Namen ein.')],
 limits='Gut zu wissen', lim=[('Der Platz zählt', 'Ein Preset passt, wenn der Projektor fast genauso steht wie beim Speichern.'), ('Zuerst XGIMI', 'Getestet mit dem G0035 und Android 14. Andere Marken kommen als Treiber dazu. Auf einem unbekannten Beamer ändert Spike nichts.'), ('Bleibt zu Hause', 'Deine Orte liegen auf dem Projektor. Kein Konto, keine Werbung, keine Analyse.')],
 don='Spike unterstützen', donp='Wenn dir Spike ein paar Runden durchs Trapez-Menü erspart, kannst du mit einem Betrag deiner Wahl etwas dazugeben. Bezahlt wird über byphil.eu bei Stripe.', donb='Betrag wählen', donu='https://byphil.eu/de/spenden?for=spike', donq='donate-qr-de.svg', dona='QR-Code für byphil.eu/de/spenden?for=spike', foot='Spike ist eine unabhängige App und steht in keiner Verbindung zu XGIMI.', sib='Vom Macher von Velin Ride', priv='Datenschutz', imp='Impressum')}
COL = ['#6fa0ff', '#ff6a4d', '#f2c230']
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
    tri = lambda a, tape=False: '<div class="g3">' + ''.join(f'<div>{f"""<div class="tape" style="background:{COL[n]}"></div>""" if tape else ""}<h3>{h}</h3><p>{p}</p></div>' for n, (h, p) in enumerate(a)) + '</div>'
    return f'''<!DOCTYPE html>
<html lang="{l}"><head><meta charset="utf-8"><title>{t['title']}</title><meta name="claude:search" content="{t['desc']}">
<meta name="description" content="{t['lead']}"><meta name="viewport" content="width=device-width,initial-scale=1">
<link rel="stylesheet" href="{t['up']}style.css"></head><body>
<header id="top"><nav class="w"><a class="brand" href="#top">{MARK}Spike</a><div><a href="#features">{t['n1']}</a><a href="#setup">{t['n2']}</a><a href="{t['other']}" hreflang="{t['olang']}" lang="{t['olang']}">{t['oname']}</a></div></nav>
<div class="w hero"><div><h1>{t['h1']}</h1><p>{t['lead']}</p><div class="row"><button id="move">{t['move']}</button><button id="ok" class="main">{t['ok']}</button></div><p id="say" role="status"></p><p class="small">{t['state']}</p></div>
<svg id="scene" viewBox="0 0 900 560" role="img" aria-label="{t['aria']}"></svg></div></header>
<section class="w"><h2>{t['how']}</h2>{tri(t['steps'], True)}</section>
<section class="w dark" id="features"><h2>{t['feat']}</h2><div class="g2">{''.join(f'<figure><img src="{t["up"]}img/screenshot-{f}.jpg" width="1920" height="1080" alt="{h}"><div><h3>{h}</h3><p>{p}</p></div></figure>' for f, h, p in t['shots'])}</div><p class="small" style="margin-top:28px">{t['shotnote']}</p></section>
<section class="w blue"><h2>{t['know']}</h2>{tri(t['knowp'])}</section>
<section class="w" id="setup"><h2>{t['setup']}</h2><p style="margin-top:14px">{t['setp']}</p><ol>{''.join(f'<li><h3>{h}</h3><p>{p}</p></li>' for h, p in t['set'])}</ol><p class="get"><a class="btn main" href="https://github.com/philffm/spike-projector/releases/latest/download/spike.apk">{t['get']}</a></p><p class="small">{t['getn']}</p></section>
<section class="w yellow"><h2>{t['limits']}</h2>{tri(t['lim'])}</section>
<section class="w" id="support"><div class="give"><div><h2>{t['don']}</h2><p>{t['donp']}</p><p><a class="btn main" href="{t['donu']}">{t['donb']}</a></p></div><img src="{t['up']}img/{t['donq']}" width="200" height="200" alt="{t['dona']}"></div></section>
<footer class="w dark small"><p>{t['foot']}</p><p>{t['sib']} · <a href="privacy.html">{t['priv']}</a> · <a href="https://byphil.eu/terms.html#impressum">{t['imp']}</a></p></footer>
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
