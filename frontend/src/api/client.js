const AUTH_STORAGE_KEY = 'florafinder_auth_session';

function toBase64(text) {
  const bytes = new TextEncoder().encode(text);
  let binary = '';
  bytes.forEach((b) => {
    binary += String.fromCharCode(b);
  });
  return btoa(binary);
}

export function buildBasicAuthHeader(username, password) {
  return `Basic ${toBase64(`${username}:${password}`)}`;
}

export function saveAuthSession(username, authHeader) {
  sessionStorage.setItem(
    AUTH_STORAGE_KEY,
    JSON.stringify({ username, authHeader })
  );
}

export function loadAuthSession() {
  const raw = sessionStorage.getItem(AUTH_STORAGE_KEY);
  if (!raw) {
    return null;
  }
  try {
    const parsed = JSON.parse(raw);
    if (parsed?.username && parsed?.authHeader) {
      return parsed;
    }
    return null;
  } catch {
    sessionStorage.removeItem(AUTH_STORAGE_KEY);
    return null;
  }
}

export function clearAuthSession() {
  sessionStorage.removeItem(AUTH_STORAGE_KEY);
}

export class ApiError extends Error {
  constructor(message, status, fieldErrors = null) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

async function apiRequest(path, { method = 'GET', body, authHeader } = {}) {
  const session = loadAuthSession();
  const header = authHeader ?? session?.authHeader;

  const headers = {
    Accept: 'application/json',
  };
  if (header) {
    headers.Authorization = header;
  }
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json';
  }

  const response = await fetch(path, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  if (response.status === 204) {
    return null;
  }

  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = null;
    }
  }

  if (!response.ok) {
    if (response.status === 401) {
      throw new ApiError(
        'Hibás felhasználónév vagy jelszó, illetve lejárt munkamenet.',
        401
      );
    }
    const fieldMessages = data?.fieldErrors
      ? Object.values(data.fieldErrors).join(' ')
      : '';
    const message =
      [data?.message, fieldMessages].filter(Boolean).join(' ') ||
      `Szerverhiba (${response.status}).`;
    throw new ApiError(message, response.status, data?.fieldErrors ?? null);
  }

  return data;
}

export async function loginWithCredentials(username, password) {
  const authHeader = buildBasicAuthHeader(username, password);
  await apiRequest('/api/plants', { authHeader });
  saveAuthSession(username, authHeader);
  return { username, authHeader };
}

export const plantsApi = {
  list: () => apiRequest('/api/plants'),
  create: (payload) => apiRequest('/api/plants', { method: 'POST', body: payload }),
  update: (id, payload) =>
    apiRequest(`/api/plants/${id}`, { method: 'PUT', body: payload }),
  remove: (id) => apiRequest(`/api/plants/${id}`, { method: 'DELETE' }),
};

export const observationsApi = {
  list: (plantSpeciesId) => {
    const query = plantSpeciesId ? `?plantSpeciesId=${plantSpeciesId}` : '';
    return apiRequest(`/api/observations${query}`);
  },
  create: (payload) =>
    apiRequest('/api/observations', { method: 'POST', body: payload }),
  update: (id, payload) =>
    apiRequest(`/api/observations/${id}`, { method: 'PUT', body: payload }),
  remove: (id) => apiRequest(`/api/observations/${id}`, { method: 'DELETE' }),
};

export const identifyApi = {
  identify: (payload) =>
    apiRequest('/api/identify', { method: 'POST', body: payload }),
};
