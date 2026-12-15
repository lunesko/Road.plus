import {analyze} from './api/roadApi.js';
import {createStore} from './state/store.js';
import {render} from './ui/sidebarView.js';

const form = document.querySelector('#settings');
const store = createStore({points:[],result:null,busy:false,error:'',units:'km'});
store.subscribe(render);
let pending, map;
/** Cancel stale calculations when the points or inputs change. */
function invalidate() {
  pending?.abort();
  pending = null;
  map?.route(null);
  store.update({result:null,busy:false,error:''});
}
/** @param {import('./api/roadApi.js').GeoPoint[]} points */
function select(points) {
  invalidate();
  map?.points(points);
  store.update({points});
}
document.querySelector('#reset').addEventListener('click',() => select([]));
form.addEventListener('input', event => {
  if (event.target.name === 'units') store.update({units:event.target.value});
  else invalidate();
});
form.addEventListener('submit',async event => {
  event.preventDefault();
  const [start,end] = store.get().points;
  if (!end || pending) return;
  const controller = new AbortController();
  pending = controller;
  store.update({busy:true,error:''});
  const fields = new FormData(form);
  try {
    const result = await analyze({start,end,ambientTemp:Number(fields.get('temp')),roughness:Number(fields.get('roughness')),
      profile:{litersPer100Km:Number(fields.get('consumption')),pricePerLiter:fields.get('price'),currency:fields.get('currency')}},controller.signal);
    if (!controller.signal.aborted) {
      map.route(result);
      store.update({result});
    }
  } catch (e) {
    if (!controller.signal.aborted) store.update({error:e.message});
  } finally {
    if (pending === controller) {
      pending = null;
      store.update({busy:false});
    }
  }
});
try {
  const {createMap} = await import('./map/mapController.js');
  map = createMap(point => {
    const points = store.get().points;
    select(points.length === 1 ? [...points,point] : [point]);
  });
} catch {
  store.update({error:'Не вдалося завантажити карту. Перевірте з’єднання та підтримку WebGL.'});
}
