import {distanceKm,bearing} from '../map/geoUtils.js';
/** @param {string} id */
const byId = id => document.getElementById(id);
/** @param {number} n @param {number} digits */
const fmt = (n,digits) => n.toLocaleString('uk-UA',{maximumFractionDigits:digits});
/** @param {import('../api/roadApi.js').RouteResult} result */
function plot(result) {
  const heights = result.elevationMeters;
  const low = heights.reduce((a,b)=>Math.min(a,b)), high = heights.reduce((a,b)=>Math.max(a,b));
  let distance = 0;
  const vertices = heights.map((height,i) => {
    if (i) distance += result.segments[i-1].distanceKm;
    return `${300*distance/result.distanceKm},${75-70*(height-low)/Math.max(1,high-low)}`;
  });
  const ns = 'http://www.w3.org/2000/svg';
  const svg = document.createElementNS(ns,'svg'), line = document.createElementNS(ns,'polyline');
  svg.setAttribute('viewBox','0 0 300 80');
  svg.setAttribute('aria-label',`Висота від ${fmt(low,0)} до ${fmt(high,0)} м`);
  svg.setAttribute('role','img');
  line.setAttribute('points',vertices.join(' '));
  line.setAttribute('fill','none'); line.setAttribute('stroke','currentColor'); line.setAttribute('stroke-width','2');
  svg.append(line);
  byId('chart').replaceChildren(svg,document.createTextNode(`${fmt(low,0)}–${fmt(high,0)} м`));
}
/** @param {{points:import('../api/roadApi.js').GeoPoint[],result:import('../api/roadApi.js').RouteResult|null,busy:boolean,error:string,units:string}} state */
export function render({points,result,busy,error,units}) {
  const [a,b] = points;
  const scale = units === 'mi' ? 1/1.609344 : 1, label = units === 'mi' ? 'миль' : 'км';
  byId('selection').textContent = b ? `A → B · по прямій ${fmt(distanceKm(a,b)*scale,1)} ${label} · ${fmt(bearing(a,b),0)}°` :
    a ? 'Тепер виберіть точку B на карті.' : 'Виберіть точку A на карті.';
  byId('analyze').disabled = !b || busy;
  const notes = [];
  if (result?.directEstimate) notes.push('Дорожній маршрут недоступний. Оцінка по прямій.');
  if (result && !result.elevationMeters.length) notes.push('Висоти недоступні. Ухил у розрахунку прийнято за 0%.');
  byId('status').textContent = error || (busy ? 'Розраховуємо маршрут…' : notes.join(' '));
  byId('metrics').textContent = result ? `${fmt(result.distanceKm*scale,1)} ${label} · ${fmt(result.fuelLiters,2)} л · ${fmt(result.fuelCost,2)} ${result.currency}` : '';
  byId('profile').hidden = !result?.elevationMeters.length;
  if (result?.elevationMeters.length) plot(result);
}
