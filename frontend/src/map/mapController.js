import maplibregl from 'https://esm.sh/maplibre-gl@5.6.1?bundle';
import {INITIAL_CENTER,TILE_URL} from '../config.js';
/** @param {import('../api/roadApi.js').GeoPoint} p */
const coords = p => [p.longitude,p.latitude];
/** @param {(p:import('../api/roadApi.js').GeoPoint)=>void} select */
export function createMap(select) {
  const map = new maplibregl.Map({container:'map',center:INITIAL_CENTER,zoom:5,style:{
    version:8,sources:{osm:{type:'raster',tiles:[TILE_URL],tileSize:256,maxzoom:19,
      attribution:'© <a href="https://www.openstreetmap.org/copyright">OpenStreetMap contributors</a>'}},
    layers:[{id:'base',type:'raster',source:'osm'}]
  }});
  let markers = [], latest = null;
  /** Render the latest route once its map source exists. */
  function draw() {
    const segments = latest?.segments || [];
    const features = segments.length ? [{type:'Feature',properties:{},geometry:{type:'LineString',
      coordinates:[coords(segments[0].start),...segments.map(s => coords(s.end))]}}] : [];
    map.getSource('route')?.setData({type:'FeatureCollection',features});
  }
  map.on('load', () => {
    map.addSource('route',{type:'geojson',data:{type:'FeatureCollection',features:[]}});
    map.addLayer({id:'path',type:'line',source:'route',paint:{'line-color':'#087b62','line-width':5}});
    draw();
  });
  map.on('click', e => select({latitude:e.lngLat.lat,longitude:e.lngLat.wrap().lng}));
  return {
    /** @param {import('../api/roadApi.js').GeoPoint[]} points */ points(points) {
      markers.forEach(m => m.remove());
      markers = points.map((p,i) => new maplibregl.Marker({color:i?'#bd4d25':'#087b62'})
        .setLngLat(coords(p)).setPopup(new maplibregl.Popup().setText(i?'B':'A')).addTo(map));
    },
    /** @param {import('../api/roadApi.js').RouteResult|null} result */ route(result) {
      latest = result;
      draw();
    }
  };
}
