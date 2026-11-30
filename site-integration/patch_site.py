#!/usr/bin/env python3
"""Patch the CURRENT GU GO index.html without changing the original file.
Only matches known source anchors; aborts if source differs. No backend keys modified.
"""
import argparse, re
from pathlib import Path
p=argparse.ArgumentParser();p.add_argument('source',type=Path);p.add_argument('output',type=Path);a=p.parse_args()
if a.source.resolve()==a.output.resolve():raise SystemExit('Use a different output filename; original must be kept.')
s=a.source.read_text(encoding='utf-8')
if 'GUONE_SITE_ADAPTER_100' in s:raise SystemExit('Already patched.')
if 'nasraskcwgyuznaynfax.supabase.co' not in s:raise SystemExit('Unexpected Supabase host. Review configuration.')
def once(old,new):
    global s
    if s.count(old)!=1:raise SystemExit('Source differs; no output written. Anchor: '+old[:90])
    s=s.replace(old,new,1)
once('const sb=window.supabase.createClient(SUPABASE_URL,SUPABASE_ANON_KEY);', '''/* GUONE_SITE_ADAPTER_100 */
const guoneApp=/\\bGUONE\\/1\\.0\\.0\\b/.test(navigator.userAgent);
const sb=window.supabase.createClient(SUPABASE_URL,SUPABASE_ANON_KEY,guoneApp?{auth:{flowType:'pkce',detectSessionInUrl:false,persistSession:true}}:undefined);
async function guoneFinishAuth(){
  if(!guoneApp || !location.hash.startsWith('#guone-auth-code='))return;
  const code=new URLSearchParams(location.hash.slice(1)).get('guone-auth-code');
  history.replaceState(null,'',location.pathname+location.search+'#kirish');
  let started=0;try{started=Number(localStorage.getItem('guone-oauth-pending')||0);localStorage.removeItem('guone-oauth-pending');}catch(_){return;}
  if(!code||!started||Date.now()-started>900000||Date.now()<started)return;
  try{const {error}=await sb.auth.exchangeCodeForSession(code);if(error)throw error;history.replaceState(null,'',location.pathname+location.search+'#profil');}
  catch(e){setTimeout(()=>toast('Kirish yakunlanmadi. Qayta urinib ko‘ring.'),500);}
}
async function guoneProvider(provider){
  if(!guoneApp)throw new Error('Bu kirish usuli GU ONE ilovasiga mo‘ljallangan.');
  const {data,error}=await sb.auth.signInWithOAuth({provider,options:{redirectTo:'guone://auth/callback',skipBrowserRedirect:true}});
  if(error)throw error;if(!data?.url)throw new Error('Kirish havolasi olinmadi.');
  localStorage.setItem('guone-oauth-pending',String(Date.now()));location.assign(data.url);
}
''')
once("function googleLogin(){\n  return sb.auth.signInWithOAuth", "function googleLogin(){\n  if(guoneApp)return guoneProvider('google');\n  return sb.auth.signInWithOAuth")
# Keep existing browser login UI unchanged. App receives the existing email handlers and optional Telegram provider.
once('<p class="note">Kirish Google orqali amalga oshiriladi. Parol kerak emas.</p>', '''${guoneApp?`<button class="btn" id="guone-telegram" type="button">Telegram orqali kirish</button>
    <details><summary>Email orqali kirish</summary><form id="f-login"><label>Email<input name="email" type="email" required autocomplete="email"></label><label>Parol<input name="password" type="password" required autocomplete="current-password"></label><button type="submit" class="btn solid">Kirish</button><p class="err" role="alert"></p></form></details>
    <details><summary>Ro‘yxatdan o‘tish</summary><form id="f-reg"><label>Ism<input name="name" minlength="2" maxlength="30" required></label><label>Email<input name="email" type="email" required autocomplete="email"></label><label>Parol<input name="password" type="password" minlength="8" required autocomplete="new-password"></label><button type="submit" class="btn solid">Ro‘yxatdan o‘tish</button><p class="err" role="alert"></p></form></details>
    <p class="note">Telegram va email kirish usullari serverda yoqilgan bo‘lishi kerak.</p>`:`<p class="note">Kirish Google orqali amalga oshiriladi. Parol kerak emas.</p>`}'''.replace('`<button','`<button'))
# Above replacement is inside an existing JS template literal; nested template literals are legal inside ${...}.
once("if(t.closest('#btn-google'))", "if(t.closest('#guone-telegram')){e.preventDefault();try{await guoneProvider('custom:telegram')}catch(err){toast(err.message||'Telegram kirishda xatolik')}return}\n  if(t.closest('#btn-google'))")
# Avoid awaiting calls on the same Supabase client inside its auth-state callback lock.
start='sb.auth.onAuthStateChange(async(event,session)=>{'
end='\n});\n\nconst needUser='
once(start,'sb.auth.onAuthStateChange((event,session)=>{setTimeout(async()=>{try{')
once(end,'\n}catch(e){console.warn(e)}},0);});\n\nconst needUser=')
once('restoreSupabaseSession().then(loadSiteContent)', 'guoneFinishAuth().then(restoreSupabaseSession).then(loadSiteContent)')
# Default dark palette matches the app; the existing theme toggle still works.
once("if(savedTheme==='dark'||savedTheme==='light')root.dataset.theme=savedTheme;", "if(savedTheme==='dark'||savedTheme==='light')root.dataset.theme=savedTheme;else if(guoneApp)root.dataset.theme='dark';")
# Keep site unchanged outside WebView; don't hide site controls or alter roles.
a.output.write_text(s,encoding='utf-8');print('Created:',a.output)
