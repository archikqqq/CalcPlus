"use strict";

function format(n) {
  if (!Number.isFinite(n)) throw Error("Нет вещественного результата");
  return String(+n.toPrecision(13)).replace(".", ",").replaceAll("-", "−");
}

// Recursive descent keeps typed input separate from executable JavaScript.
function calculate(source, degrees = true, ans = 0) {
  const tokens = source.replaceAll(",", ".").replaceAll("−", "-")
    .match(/\d+\.?\d*(?:e[+-]\d+)?|\.\d+|Ans|[a-z]+|\S/g) || [];
  let i = 0;
  const eat = t => tokens[i] === t && !!++i;
  function atom() {
    const t = tokens[i++];
    if (t === "π") return Math.PI;
    if (t === "e") return Math.E;
    if (t === "Ans") return ans;
    if (t === "(") {
      const n = sum();
      if (!eat(")") && i < tokens.length) throw Error("Проверьте скобки");
      return n;
    }
    const angle = degrees ? Math.PI/180 : 1;
    const functions = {
      sin: n => Math.sin(n*angle), cos: n => Math.cos(n*angle),
      tan: n => {
        if (Math.abs(n % (degrees ? 180 : Math.PI)) === (degrees ? 90 : Math.PI/2))
          throw Error("Тангенс не определён");
        return Math.tan(n*angle);
      },
      asin: n => Math.asin(n)/angle, acos: n => Math.acos(n)/angle,
      atan: n => Math.atan(n)/angle, ln: Math.log, log: Math.log10, "√": Math.sqrt
    };
    if (Object.hasOwn(functions,t)) return functions[t](atom());
    if (!Number.isFinite(+t)) throw Error("Проверьте выражение");
    return +t;
  }
  function power() {
    if (eat("-")) return -power();
    if (eat("+")) return power();
    let n = atom();
    while (true) {
      if (eat("%")) n /= 100;
      else if (eat("!")) {
        if (!Number.isInteger(n) || n < 0 || n > 170) throw Error("Для n! введите целое от 0 до 170");
        let p = 1;
        for (let j = 2; j <= n; j++) p *= j;
        n = p;
      } else break;
    }
    return eat("^") ? n ** power() : n;
  }
  function product() {
    let n = power();
    while (i < tokens.length) {
      if (eat("×")) n *= power();
      else if (eat("÷")) {
        const d = power();
        if (d === 0) throw Error("Делить на ноль нельзя");
        n /= d;
      } else if (/^[a-zA-Zπ√(]/.test(tokens[i]) || (tokens[i-1] === ")" && /^\d/.test(tokens[i]))) n *= power();
      else break;
    }
    return n;
  }
  function sum() {
    let n = product();
    while (i < tokens.length) {
      if (eat("+")) n += product();
      else if (eat("-")) n -= product();
      else break;
    }
    return n;
  }
  const value = sum();
  if (i !== tokens.length) throw Error("Проверьте выражение");
  if (!Number.isFinite(value)) throw Error("Нет вещественного результата");
  return value;
}

function fraction(a,b) {
  if (!b) throw Error("Знаменатель не может быть нулём");
  if (b < 0n) { a = -a; b = -b; }
  let x = a < 0n ? -a : a, y = b;
  while (y) [x,y] = [y,x%y];
  return [a/x,b/x];
}

function mixed([w,n,d]) {
  if (![w||"0",n,d].every(v => /^-?\d+$/.test(v))) throw Error("Заполните числитель и знаменатель");
  const sign = w.startsWith("-") ? -1n : 1n;
  return fraction(BigInt(w)*BigInt(d)+sign*BigInt(n),BigInt(d));
}

function fractionOp(values,op) {
  const [a,b] = mixed(values.slice(0,3)), [c,d] = mixed(values.slice(3));
  if (op === "÷" && !c) throw Error("Делить на ноль нельзя");
  return fraction(...({"+":[a*d+c*b,b*d],"−":[a*d-c*b,b*d],"×":[a*c,b*d],"÷":[a*d,b*c]})[op]);
}

function decimalFraction(s) {
  if (!/^-?\d+[.,]?\d*$/.test(s)) throw Error("Введите десятичное число");
  const [a,b=""] = s.split(/[.,]/);
  return fraction(BigInt(a+b),10n**BigInt(b.length));
}

function fractionText([n,d]) {
  return d === 1n ? String(n) : n+"/"+d;
}

const units = {
  "Длина":{"м":1,"км":1000,"см":.01,"мм":.001,mi:1609.344,ft:.3048,in:.0254},
  "Масса":{"кг":1,"г":.001,"мг":1e-6,"т":1000,lb:.45359237,oz:.02834952},
  "Температура":{"°C":1,"°F":1,K:1},
  "Объём":{"л":1,"мл":.001,"м³":1000,gal:3.78541178},
  "Площадь":{"м²":1,"км²":1e6,"га":1e4,"а":100,"ft²":.09290304},
  "Скорость":{"м/с":1,"км/ч":1/3.6,mph:.44704,kn:.514444},
  "Время":{"с":1,"мс":.001,"мин":60,"ч":3600,"дн":86400},
  "Данные":{B:1,KB:1024,MB:1024**2,GB:1024**3,TB:1024**4}
};

function convert(category,from,to,s) {
  const n = Number(s.trim().replace(",","."));
  if (!s.trim() || !Number.isFinite(n)) throw Error("Введите число");
  const u = units[category];
  if (from === to) return n;
  if (category !== "Температура") return n*u[from]/u[to];
  const c = from === "°F" ? (n-32)*5/9 : from === "K" ? n-273.15 : n;
  return to === "°F" ? c*9/5+32 : to === "K" ? c+273.15 : c;
}
