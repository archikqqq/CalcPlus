"use strict";
const $ = selector => document.querySelector(selector);
const $$ = selector => [...document.querySelectorAll(selector)];
const paths = {
  calc:"M7 2h10q3 0 3 3v14q0 3-3 3H7q-3 0-3-3V5q0-3 3-3ZM8 7h8M8 12h.2M12 12h.2M16 12h.2M8 16h.2M12 16h.2M16 16v2",
  science:"M3 9h10M4 20q4 1 5-6l1-6q1-6 6-5M14 13l7 7M21 13l-7 7",
  fractions:"M5 5h2v5M5 10h4M4 20 20 4M15 15q1-2 3-1c4 2-3 4-3 6h5",
  convert:"M3 7h17l-4-4M21 17H4l4 4",
  ai:"M10 4Q11 13 19 14Q11 15 10 23Q9 15 1 14Q9 13 10 4ZM18 1Q18.4 5 22 5.5Q18.4 6 18 10Q17.6 6 14 5.5Q17.6 5 18 1Z",
  sample:"M5 3h14q2 0 2 2v14q0 2-2 2H5q-2 0-2-2V5q0-2 2-2ZM7 8h10M7 12h6M7 16h3",
  reset:"M4 10a8.3 8.3 0 1 1 1.6 7.3M4 4v6h6",
  history:"M4 10a8.3 8.3 0 1 1 1.6 7.3M4 4v6h6M12 7v5l3 2",
  down:"M7 10l5 5 5-5", check:"M5 12l4 4L19 6", close:"M6 6l12 12M18 6 6 18",
  expand:"M4 9V4h5m6 0h5v5m0 6v5h-5m-6 0H4v-5",
  shrink:"M9 4v5H4m16 0h-5V4m0 16v-5h5M4 15h5v5",
  phone:"M7 2h10q2 0 2 2v16q0 2-2 2H7q-2 0-2-2V4q0-2 2-2ZM10 18h4",
  rotate:"M2 9a9.5 9.5 0 0 1 8-7M6 9H2V5M22 15a9.5 9.5 0 0 1-8 7M18 15h4v4M5 13l8-8 6 6-8 8z",
  sun:"M17 12a5 5 0 1 1-10 0 5 5 0 0 1 10 0ZM12 1v2m0 18v2M1 12h2m18 0h2M4 4l1.5 1.5m13 13L20 20M4 20l1.5-1.5m13-13L20 4",
  moon:"M21 14A9 9 0 0 1 10 3a9 9 0 1 0 11 11Z",
  black:"M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0ZM12 6a6 6 0 1 1 0 12Z",
  gear:"M10 2h4l.7 2.4 2.1 1.2 2.4-.5 2 3.6-1.7 1.9v2.8l1.7 1.9-2 3.6-2.4-.5-2.1 1.2L14 22h-4l-.7-2.4-2.1-1.2-2.4.5-2-3.6 1.7-1.9v-2.8L2.8 8.7l2-3.6 2.4.5 2.1-1.2ZM15.5 12a3.5 3.5 0 1 1-7 0 3.5 3.5 0 0 1 7 0Z",
  del:"M2 12l6-8h12q2 0 2 2v12q0 2-2 2H8ZM11 9l6 6m0-6-6 6",
  sliders:"M3 7h3m5 0h10M3 17h10m5 0h3M11 7a2.5 2.5 0 1 1-5 0 2.5 2.5 0 1 1 5 0ZM18 17a2.5 2.5 0 1 1-5 0 2.5 2.5 0 1 1 5 0Z",
  copy:"M9 8h10q2 0 2 2v10q0 2-2 2H9q-2 0-2-2V10q0-2 2-2ZM16 4V2H3v14h1",
  arrow:"M4 12h16m-7-7 7 7-7 7"
};
const icon = name => `<svg aria-hidden="true" viewBox="0 0 24 24" class="icon ${name}"><path d="${paths[name]}"/></svg>`;
const ib = (action,name,title) => `<button data-action="${action}" title="${title}" aria-label="${title}">${icon(name)}</button>`;
const esc = s => String(s).replaceAll("&","&amp;").replaceAll("<","&lt;").replaceAll(">","&gt;").replaceAll('"',"&quot;");
$$("[data-icon]").forEach(el => {
  el.insertAdjacentHTML("afterbegin",icon(el.dataset.icon));
  if (el.title) el.setAttribute("aria-label",el.title);
});
const modes = ["Обычный","Инженерный","Дроби","Конвертер","ИИ-решатель"];
const symbols = ["calc","science","fractions","convert","ai"];
const palettes = [
  ["Сирень","#6043ce","#e6deff","#d5c7ff","#30205d"],
  ["Океан","#1561b8","#d9eaff","#bdd9ff","#082f64"],
  ["Мята","#006d57","#c4f4e3","#a1ead5","#003b30"],
  ["Персик","#9b481d","#ffe3d2","#ffcaa9","#532404"],
  ["Роза","#a7326d","#ffdfec","#ffc5e1","#571436"]
];
const themes = ["Светлая","Тёмная","AMOLED","Система"];
const sheet = $("#sheet"), outside = $("#outside"), screenEl = $("#screen"), page = $("#page");
const system = matchMedia("(prefers-color-scheme: dark)");
const mobile = matchMedia("(max-width: 899px)");
let mode=0, old=false, theme=0, palette=0, landscape=false, monet=true, haptic=2;
let expr="128×36", previous="", ans=0, memory=0, final=false, degrees=true, initial=true, failed=false;
let frac=["","1","2","","1","3"], op="+", decimal="0,75";
let category="Длина", from="м", to="км", amount="1500";
let promptText="Найдите 15% от 2 400", aiState="", model="gemini-2.5-flash-lite";
let timer, aiTimer;

function sizeDevice() {
  const stage = $("#stage");
  let [w,h] = $("#deviceSize").value.split(",").map(Number);
  if (landscape) [w,h]=[h,w];
  const direct = mobile.matches && !landscape && !document.body.classList.contains("simulate");
  document.body.classList.toggle("wide",landscape || (direct && innerWidth>innerHeight));
  document.body.classList.toggle("direct",direct);
  const device=$("#device");
  device.style.width = direct ? "100%" : (w+20)+"px";
  device.style.height = direct ? "100%" : (h+20)+"px";
  device.style.setProperty("--zoom",direct ? 1 : Math.min(1.05,(stage.clientWidth-8)/(w+20),(stage.clientHeight-8)/(h+20)));
  screenEl.classList.toggle("short",screenEl.clientHeight<800);
  if ($("#expression")) updateDisplay();
}
new ResizeObserver(sizeDevice).observe($("#stage"));
function appearance() {
  const dark = theme===3 ? system.matches : theme!==0;
  screenEl.classList.toggle("dark",dark);
  screenEl.classList.toggle("amoled",theme===2);
  const colors=palettes[monet ? palette : 0];
  ["--base","--pale","--tint","--ink"].forEach((v,i)=>screenEl.style.setProperty(v,colors[i+1]));
  $$(".themes").forEach(box=>box.innerHTML=themes.slice(0,box.closest("#sheet")?4:3).map((t,i)=>
    `<button aria-pressed="${theme===i}" data-theme="${i}">${icon(["sun","moon","black","phone"][i])}${t}</button>`).join(""));
  $$(".palette").forEach(box=>box.innerHTML=palettes.map(([title,c,p,t],i)=>
    `<button style="--c:${c};--p:${p};--t:${t}" data-color="${i}" title="${title}" aria-label="${title}" aria-pressed="${monet && i===palette}">${icon("check")}</button>`).join(""));
  if ($("#monet")) $("#monet").checked=monet;
}
system.addEventListener("change",appearance);
function modeList() {
  return modes.map((name,i)=>`<button data-mode="${i}" aria-pressed="${i===mode}">${icon(symbols[i])}${name}</button>`).join("");
}
function render() {
  $("#toast").textContent="";
  screenEl.classList.toggle("old",old);
  screenEl.classList.toggle("sci",mode===1);
  screenEl.classList.toggle("extra",mode>=2);
  $("nav").innerHTML=modeList();
  $$("[data-view]").forEach(b=>b.setAttribute("aria-pressed",(b.dataset.view==="old")===old));
  const history=mode<2 ? ib("ans","history","Вставить прошлый ответ (Ans)") : "";
  $("#bar").innerHTML=old ? `<div class="tabs">${modeList()}</div>${ib("settings","gear","Настройки")}` :
    `<button class="mode" data-action="modes">${icon(symbols[mode])}${modes[mode]}${icon("down")}</button>${history}${ib("settings","gear","Настройки")}`;
  if(old) $(".tabs").scrollLeft=$(".tabs [aria-pressed=true]").offsetLeft-$(".tabs").offsetLeft;
  if (mode<2) calculator();
  else if (mode===2) fractions();
  else if (mode===3) converter();
  else ai();
  page.scrollTop=0;
}

const keys = ["AC","( )","%","÷","7","8","9","×","4","5","6","−","1","2","3","+","0",",","⌫","="];
const names = {"AC":"Очистить всё","⌫":"Удалить символ","( )":"Скобки","÷":"Разделить","×":"Умножить","−":"Вычесть","+":"Прибавить","=":"Равно","!":"n!","^":"xʸ","√(":"√"};
function key(k) {
  const label = k==="⌫"?icon("del"):["!","^","√("].includes(k)?names[k]:k.replace(/([a-z])\($/,"$1");
  const role = k==="AC"?"clear":k==="="?"equals":["×","÷","−","+"].includes(k)?"operator": ["( )","%"].includes(k)?"aux":"";
  return `<button class="key ${role}" data-key="${k}" aria-label="${names[k]||label}">${label}</button>`;
}
function calculator() {
  page.innerHTML=`<div id="display" title="Удерживайте, чтобы скопировать. Смахните, чтобы удалить символ.">
    ${old?ib("ans","history","Вставить прошлый ответ"):""}<small id="memory"></small>
    <div id="expression"></div><div id="result" aria-live="polite"></div></div>
    ${mode===1 ? `<div class="functions"><div class="memory">${["MC","MR","M+","M−","Ans"].map(key).join("")}</div>
    <div class="scientific">${["sin(","cos(","tan(",degrees?"DEG":"RAD","asin(","acos(","atan(","!","ln(","log(","√(","^","π","e","(",")"].map(key).join("")}</div></div>`:""}
    <div class="pad">${keys.map(key).join("")}</div>`;
  updateDisplay();
  const panel=$("#display");
  let start,held;
  panel.onpointerdown=e=>{
    if(e.target.closest("button")) return;
    start=e.clientX;
    panel.setPointerCapture(e.pointerId);
    held=setTimeout(()=>{start=null; copyValue($("#result").classList.contains("error")?expr:$("#result").textContent.replaceAll(" ",""));},550);
  };
  panel.onpointermove=e=>{if(Math.abs(e.clientX-start)>12) clearTimeout(held);};
  panel.onpointercancel=()=>{clearTimeout(held);start=null;};
  panel.onpointerup=e=>{
    clearTimeout(held);
    if(start!=null && Math.abs(e.clientX-start)>55 && $("#expression").scrollWidth<=$("#expression").clientWidth) press("⌫");
    start=null;
  };
}
async function copyValue(s) {
  try { await navigator.clipboard.writeText(s); toast("Скопировано"); }
  catch { toast("Браузер заблокировал копирование"); }
}
function group(s) {
  return s.replace(/\d+(?:,\d+)?/g,n=>{
    const [int,dec]=n.split(",");
    return int.replace(/\B(?=(\d{3})+(?!\d))/g," ")+(dec?","+dec:"");
  });
}
function updateDisplay(showError=failed) {
  const line=$("#expression"), result=$("#result");
  let value, error="";
  try { value=expr?format(calculate(expr,degrees,ans)):"0"; }
  catch(e) { if(showError) error=e.message; }
  failed=!!error;
  const editing = !final && !!expr && (!value || /^−?\d+,?\d*$/.test(expr));
  const raw = final?previous:expr;
  line.textContent=(editing&&!error?"":group(raw).replace(/([+×÷−])/g," $1 ").trim())+(final?" =":"");
  result.textContent=error || group(editing?expr:value);
  if(old && !final && line.textContent && !error) line.textContent=group(expr);
  result.classList.toggle("solo",!line.textContent);
  result.classList.toggle("error",!!error);
  $("#memory").textContent=memory?"M  "+format(memory):"";
  for (const el of [line,result]) {
    el.style.fontSize="";
    if(el.scrollWidth>el.clientWidth && !error) {
      const px=parseFloat(getComputedStyle(el).fontSize);
      el.style.fontSize=Math.max(el===line?19:31,Math.floor(px*el.clientWidth/el.scrollWidth))+"px";
    }
    el.scrollLeft=el.scrollWidth;
  }
}
function press(k) {
  if (mode>1) return;
  failed=false;
  if(haptic && navigator.vibrate && matchMedia("(pointer:coarse)").matches) navigator.vibrate([0,5,10,18][haptic]);
  if(k==="DEG"||k==="RAD"){degrees=!degrees;calculator();return;}
  if(["MC","M+","M−"].includes(k)){
    try {
      const next = k==="MC"?0:memory+(k==="M+"?1:-1)*calculate(expr||"0",degrees,ans);
      toast(k==="MC"?"Память очищена":"В памяти "+format(next));
      memory=next;
    } catch(e){toast(e.message);}
    updateDisplay();return;
  }
  if(k==="=" && expr){
    try {
      const n=calculate(expr,degrees,ans);
      if(!final) previous=expr;
      expr=format(n);ans=n;final=true;initial=false;
      if(!matchMedia("(prefers-reduced-motion: reduce)").matches) $("#result").animate([{transform:"translateY(12px)",opacity:.4},{transform:"none",opacity:1}],{duration:240});
    } catch {updateDisplay(true);return;}
  } else if(k==="=") return;
  else {
    const operator=/^[+×÷−^%!]$/.test(k);
    if ((final||initial) && !operator && k!=="⌫") expr="";
    final=initial=false;
    if(k==="AC") expr="";
    else if(k==="⌫") expr=expr.replace(/(a?(sin|cos|tan)\(|log\(|ln\(|√\(|Ans|.)$/,"");
    else {
      if(expr.length>180) return toast("Достигнут предел длины выражения");
      if(k==="MR") k="("+format(memory)+")";
      if(k==="( )") k=expr.split("(").length>expr.split(")").length && /[\dπe)!%s]$/.test(expr)?")":"(";
      if(k===",") {
        if(/\d*,\d*$/.test(expr)) return;
        if(!/\d$/.test(expr)) k="0,";
      }
      if(/^[+×÷^]$/.test(k) && /[+×÷−^]$/.test(expr)) expr=expr.slice(0,-1);
      if(!expr && /^[×÷+^%!]$/.test(k)) return updateDisplay();
      expr+=k;
    }
  }
  updateDisplay();
}
function output(selector,fn) {
  const box=$(selector);
  try { box.textContent=fn();box.classList.remove("error"); }
  catch(e){ box.textContent=e.message;box.classList.add("error"); }
}
const field=(id,label,v)=>`<input id="${id}" aria-label="${label}" inputmode="decimal" maxlength="28" value="${esc(v)}" placeholder="0">`;
function fractions() {
  const part=n=>`<div class="mixed">${field("f"+n,"Целая часть",frac[n])}
    <div>${field("f"+(n+1),"Числитель",frac[n+1])}${field("f"+(n+2),"Знаменатель",frac[n+2])}</div></div>`;
  page.innerHTML=`<article><h3>${old?"Калькулятор дробей (BigInteger)":"Смешанные числа"}</h3>
    <div class="pair">${part(0)}<strong id="sign">${op}</strong>${part(3)}</div>
    <div class="segment">${["+","−","×","÷"].map(o=>`<button data-op="${o}" aria-pressed="${o===op}">${o}</button>`).join("")}</div></article>
    <article class="answer"><h3>Результат</h3><output id="fraction"></output><div id="variants"></div></article>
    <article><h3>Из десятичной в обыкновенную</h3><div class="pair">${field("decimal","Десятичное число",decimal)}${icon("arrow")}<output id="simple"></output></div></article>`;
  frac.forEach((v,i)=>$("#f"+i).oninput=e=>{frac[i]=e.target.value;fractionResults();});
  $("#decimal").oninput=e=>{decimal=e.target.value;fractionResults();};
  fractionResults();
}
function fractionResults(){
  $("#variants").textContent="";
  output("#fraction",()=>{
    const [n,d]=fractionOp(frac,op);
    const rem=(n<0n?-n:n)%d;
    const approx=format(Number(n)/Number(d));
    $("#variants").textContent=(rem && n/d ? "Смешанная  "+(n/d)+" "+rem+"/"+d+"  ·  ":"")+"Десятичная  "+approx;
    return fractionText([n,d]);
  });
  output("#simple",()=>fractionText(decimalFraction(decimal)));
}
const options=(items,selected)=>items.map(n=>`<option ${selected===n?"selected":""}>${n}</option>`).join("");
function converter() {
  const list=Object.keys(units[category]);
  const chips=(choices,selected,name)=>`<div class="chips">${choices.map(u=>`<button data-unit="${name}" aria-pressed="${u===selected}">${u}</button>`).join("")}</div>`;
  page.innerHTML=old?`${chips(Object.keys(units),category,"cat")}
    <article>Из · ${from}${chips(list,from,"from")}${field("amount","Значение",amount)}
    ${ib("swap","convert","Поменять единицы местами")}
    В · ${to}${chips(list,to,"to")}<output id="converted"></output></article>`:
    `<label class="picker">Категория<select id="cat">${options(Object.keys(units),category)}</select>${icon("down")}</label>
    <article><h3>Из<select aria-label="Исходная единица" id="from">${options(list,from)}</select></h3>${field("amount","Значение",amount)}</article>
    ${ib("swap","convert","Поменять единицы местами")}
    <article class="answer"><h3>В<select aria-label="Конечная единица" id="to">${options(list,to)}</select></h3><output id="converted"></output></article>
    <p id="rate"></p>`;
  if(old){
    const row=$(".chips");
    row.scrollLeft=row.querySelector("[aria-pressed=true]").offsetLeft-row.offsetLeft;
    $$("[data-unit]").forEach(b=>b.onclick=()=>chooseUnit(b.dataset.unit,b.textContent));
  } else {
    for(const id of ["cat","from","to"]) $("#"+id).onchange=e=>chooseUnit(id,e.target.value);
  }
  $("#amount").oninput=e=>{amount=e.target.value;conversion();};
  conversion();
}
function chooseUnit(id,value){
  if(id==="cat"){category=value;[from,to]=Object.keys(units[category]);}
  else if(id==="from") from=value;
  else to=value;
  converter();
}
function conversion(){
  output("#converted",()=>format(convert(category,from,to,amount))+(old?" "+to:""));
  if(!old) output("#rate",()=>`1 ${from} = ${format(convert(category,from,to,"1"))} ${to}`);
}
const tasks=["Найдите 15% от 2 400","Решите уравнение 2x + 6 = 18"];
function ai() {
  page.innerHTML=`<article><h3>${old?"ИИ-решатель задач": "Условие задачи"} ${icon("ai")}</h3>
    ${old?'<button data-action="settings">Настроить ключ и модель</button><p>Демонстрационный режим</p>':""}
    <textarea aria-label="Условие задачи" maxlength="500" placeholder="Напишите задачу">${esc(promptText)}</textarea>
    <button class="primary" data-action="solve" ${aiState==="busy"?"disabled":""}>${aiState==="busy"?"Решаю…":old?"Получить пошаговое решение":"Решить задачу"}${old?"":icon("arrow")}</button></article>
    <div id="response" aria-live="polite"></div>
    <h3>Примеры для демо</h3>${tasks.map((t,i)=>`<button class="task" data-task="${i}">${t}${icon("arrow")}</button>`).join("")}
    <p>Демонстрация без подключения к Gemini. Выберите пример или введите арифметическое выражение.</p>`;
  $("textarea").oninput=e=>{promptText=e.target.value;aiState="";clearTimeout(aiTimer);$("#response").textContent="";$('[data-action="solve"]').disabled=false;$('[data-action="solve"]').innerHTML='Решить задачу'+icon("arrow");};
  if(aiState) $("#response").innerHTML=`<article class="answer">${aiState==="busy"?'<progress aria-label="Вычисление"></progress>':aiState}</article>`;
}
function solve() {
  aiState="busy";ai();
  aiTimer=setTimeout(()=>{
    const s=promptText.trim();
    if(s===tasks[0]) aiState="15% = 15 ÷ 100 = 0,15<br>2 400 × 0,15 = 360<output>Ответ 360</output>";
    else if(s===tasks[1]) aiState="2x = 18 − 6 = 12<br>x = 12 ÷ 2<output>Ответ 6</output>";
    else {
      try { aiState="<output>Ответ "+format(calculate(s.replaceAll("*","×").replaceAll("/","÷")))+"</output>"; }
      catch { aiState='<div class="error">В демо доступны два примера и арифметические выражения.</div>'; }
    }
    if(mode===4) ai();
  },850);
}
function toast(message){
  clearTimeout(timer);
  $("#toast").textContent=message;
  timer=setTimeout(()=>$("#toast").textContent="",1900);
}
const examples=[
  ["Обычный расчёт","128×36",0],
  ["Длинное выражение","(128,75+346,25)×(18−4)÷2+1250",0],
  ["Деление на ноль","125÷0",0],
  ["Тригонометрия","sin(30)+cos(60)",1],
  ["Малое число","10^−13",1]
];
function openSheet(title,content) {
  closeOverlay();
  sheet.firstElementChild.innerHTML=`<h2 id="sheetTitle">${title}${ib("close","close","Закрыть")}</h2>${content}`;
  sheet.hidden=false;
  $("#app").inert=true;
  sheet.querySelector("button").focus({preventScroll:true});
  sheet.firstElementChild.scrollTop=0;
}
function closeOverlay(){
  if(!outside.hidden){
    $("main").prepend($("#left"));$("main").append($("#right"));
    outside.hidden=true;
    $("main").inert=false;
  }
  sheet.hidden=true;
  $("#app").inert=false;
  sheet.firstElementChild.innerHTML="";
}
function settings(){
  openSheet("Настройки",`<h3>Тема</h3><div class="themes"></div>
    <label class="switch">Цвета Monet<input type="checkbox" id="monet"></label><div class="palette"></div>
    <h3>Виброотклик</h3><div class="segment">${["Выкл.","Лёгкий","Средний","Сильный"].map((n,i)=>`<button data-haptic="${i}" aria-pressed="${i===haptic}">${n}</button>`).join("")}</div>
    <h3>Gemini · демо</h3><label>Модель<input id="model" value="${esc(model)}" maxlength="80"></label>
    <label>API-ключ<input type="password" disabled value="example"></label><p>Демо работает локально. Ключ не требуется.</p>
    <button class="primary" data-action="save">Готово</button>`);
  appearance();
  $("#monet").onchange=e=>{monet=e.target.checked;appearance();};
}
function controls(){
  closeOverlay();
  outside.firstElementChild.innerHTML=`<h2>Просмотр${ib("close","close","Закрыть")}</h2>`;
  outside.firstElementChild.append($("#right"),$("#left"));
  outside.hidden=false;
  $("main").inert=true;
}
function chooseMode(n){closeOverlay();mode=n;render();}
const actions={
  modes:()=>openSheet("Режим",`<div class="list">${modeList()}</div>`),
  examples:()=>openSheet("Примеры",`<div class="list">${examples.map(([label,s],i)=>`<button data-example="${i}"><span>${label}<small>${s}</small></span>${icon("arrow")}</button>`).join("")}</div>`),
  settings, close:closeOverlay, controls, solve,
  ans:()=>press("Ans"), swap:()=>{[from,to]=[to,from];converter();},
  save:()=>{model=$("#model").value;closeOverlay();toast("Настройки применены");},
  rotate:()=>{landscape=!landscape;closeOverlay();sizeDevice();},
  reset:()=>{ $("#deviceSize").selectedIndex=1; location.reload(); },
  focus:()=>{
    const active=document.body.classList.toggle("focus");
    $("#leave").hidden=!active;
    closeOverlay();sizeDevice();
  }
};
document.addEventListener("click",e=>{
  if(e.target.matches(".overlay")) return closeOverlay();
  const button=e.target.closest("button");
  if(!button) return;
  const d=button.dataset;
  if(d.action) actions[d.action]();
  if(d.key) press(d.key);
  if(d.mode!==undefined) chooseMode(+d.mode);
  if(d.view){old=d.view==="old";closeOverlay();render();}
  if(d.theme!==undefined){theme=+d.theme;appearance();}
  if(d.color!==undefined){palette=+d.color;monet=true;appearance();}
  if(d.haptic!==undefined){
    haptic=+d.haptic;
    $$("[data-haptic]").forEach(b=>b.setAttribute("aria-pressed",b===button));
    navigator.vibrate?.([0,5,10,18][haptic]);
  }
  if(d.op){
    op=d.op;
    $("#sign").textContent=op;
    $$("[data-op]").forEach(b=>b.setAttribute("aria-pressed",b===button));
    fractionResults();
  }
  if(d.task!==undefined){promptText=tasks[d.task];aiState="";clearTimeout(aiTimer);ai();}
  if(d.example!==undefined){
    const [,s,m]=examples[d.example];expr=s;initial=final=false;degrees=true;
    chooseMode(m);updateDisplay(true);
  }
});
$("#deviceSize").onchange=()=>{
  document.body.classList.add("simulate");
  closeOverlay();sizeDevice();
};
mobile.addEventListener("change",()=>{closeOverlay();sizeDevice();});
document.addEventListener("keydown",e=>{
  if(e.key==="Escape"){
    if(!sheet.hidden||!outside.hidden) closeOverlay();
    else if(!$("#leave").hidden) actions.focus();
    else if(mode<2) press("AC");
    return;
  }
  if(!sheet.hidden||!outside.hidden||mode>1||e.ctrlKey||e.altKey||e.metaKey||e.target.matches("input,textarea,select")) return;
  if(e.key==="Enter" && e.target.matches("button:focus-visible:not([data-key])")) return;
  const k=({".":",","*":"×","/":"÷","-":"−",Enter:"=",Backspace:"⌫",Delete:"AC"})[e.key]||e.key;
  if(keys.includes(k)||["(",")","^","!"].includes(k)){e.preventDefault();press(k);}
});
appearance();render();sizeDevice();
document.fonts.ready.then(sizeDevice);
