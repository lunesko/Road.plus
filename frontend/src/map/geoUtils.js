/** @param {number} angle */
const radians = angle => angle * Math.PI / 180;
/** @param {import('../api/roadApi.js').GeoPoint} a @param {import('../api/roadApi.js').GeoPoint} b */
export function distanceKm(a,b) {
  const h = Math.sin(radians(b.latitude-a.latitude)/2)**2 + Math.cos(radians(a.latitude))*Math.cos(radians(b.latitude))*Math.sin(radians(b.longitude-a.longitude)/2)**2;
  return 12742*Math.asin(Math.sqrt(Math.min(1,h)));
}
/** @param {import('../api/roadApi.js').GeoPoint} a @param {import('../api/roadApi.js').GeoPoint} b */
export function bearing(a,b) {
  const delta = radians(b.longitude-a.longitude), start = radians(a.latitude), end = radians(b.latitude);
  return (Math.atan2(Math.sin(delta)*Math.cos(end),Math.cos(start)*Math.sin(end)-Math.sin(start)*Math.cos(end)*Math.cos(delta))*180/Math.PI+360)%360;
}
