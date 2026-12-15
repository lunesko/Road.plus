import {API} from '../config.js';
/** @typedef {{latitude:number,longitude:number}} GeoPoint */
/** @typedef {{litersPer100Km:number,pricePerLiter:string,currency:string}} FuelProfile */
/** @typedef {{start:GeoPoint,end:GeoPoint,profile:FuelProfile,ambientTemp:number,roughness:number}} RouteRequest */
/** @typedef {{start:GeoPoint,end:GeoPoint,distanceKm:number,elevationDeltaMeters:number,roughnessIndex:number,osmWayId:number|null}} Segment */
/** @typedef {{segments:Segment[], elevationMeters:number[],distanceKm:number,fuelLiters:number,fuelCost:number,currency:string,directEstimate:boolean}} RouteResult */
/** @param {RouteRequest} request @param {AbortSignal} signal @returns {Promise<RouteResult>} */
export async function analyze(request, signal) {
  const response = await fetch(API, {method:'POST', signal, headers:{'Content-Type':'application/json'}, body:JSON.stringify(request)});
  if (!response.ok) {
    const problem = await response.json().catch(() => ({}));
    throw new Error(problem.detail || problem.title || `HTTP ${response.status}`);
  }
  return response.json();
}
