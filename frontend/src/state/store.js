/** @template T @param {T} initial Initial immutable-by-convention snapshot. */
export function createStore(initial) {
  let state = Object.freeze({...initial});
  const listeners = new Set();
  return {
    /** @returns {T} */ get: () => state,
    /** @param {Partial<T>} patch */ update(patch) {
      state = Object.freeze({...state, ...patch});
      for (const fn of listeners) fn(state);
    },
    /** @param {(value:T)=>void} fn */ subscribe(fn) {
      listeners.add(fn);
      fn(state);
      return () => listeners.delete(fn);
    }
  };
}
