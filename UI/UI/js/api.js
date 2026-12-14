// ===== API BASE URL =====
const API = 'http://localhost:8080/api';

// ===== GENERIC FETCH HELPERS =====
// The login token is saved (inside the "bms_user" object) by setLoggedInUser() in utils.js
function getAuthToken() {
    try {
        const u = JSON.parse(localStorage.getItem('bms_user'));
        return u && u.token ? u.token : null;
    } catch { return null; }
}

async function request(method, endpoint, data) {
    const headers = {};
    if (data !== undefined && data !== null) headers['Content-Type'] = 'application/json';
    const token = getAuthToken();
    if (token) headers['Authorization'] = `Bearer ${token}`;

    const res = await fetch(`${API}${endpoint}`, {
        method,
        headers,
        body: (data !== undefined && data !== null) ? JSON.stringify(data) : undefined
    });

    if (!res.ok) {
        const err = await res.json().catch(() => ({}));
        // 401 on any page except the login call itself = no/expired token -> send to login
        if (res.status === 401 && endpoint !== '/users/login') {
            localStorage.removeItem('bms_user');
            alert('Please log in again.');
            window.location.href = window.location.pathname.includes('/pages/') ? 'login.html' : 'pages/login.html';
            throw new Error('Please log in again');
        }
        if (res.status === 403 && !err.message) throw new Error('You do not have permission to do this');
        throw new Error(err.message || res.statusText || 'Request failed');
    }
    const text = await res.text();
    try { return JSON.parse(text); } catch { return text; }
}

const apiGet = (endpoint) => request('GET', endpoint);
const apiPost = (endpoint, data) => request('POST', endpoint, data);
const apiPut = (endpoint, data) => request('PUT', endpoint, data);
const apiDelete = (endpoint) => request('DELETE', endpoint);

// ===== USER APIs =====
const UserAPI = {
    register: (data) => apiPost('/users/register', data),
    login: (data) => apiPost('/users/login', data),
    getAll: () => apiGet('/users'),
    getById: (id) => apiGet(`/users/${id}`)
};

// ===== CITY APIs =====
const CityAPI = {
    add: (data) => apiPost('/cities', data),
    getAll: () => apiGet('/cities'),
    getById: (id) => apiGet(`/cities/${id}`)
};

// ===== MOVIE APIs =====
const MovieAPI = {
    add: (data) => apiPost('/movies', data),
    getAll: () => apiGet('/movies'),
    getById: (id) => apiGet(`/movies/${id}`),
    search: (title) => apiGet(`/movies/search?title=${encodeURIComponent(title)}`),
    getByGenre: (genre) => apiGet(`/movies/genre/${genre}`),
    getByLanguage: (lang) => apiGet(`/movies/language/${lang}`),
    update: (id, data) => apiPut(`/movies/${id}`, data),
    delete: (id) => apiDelete(`/movies/${id}`)
};

// ===== THEATER APIs =====
const TheaterAPI = {
    add: (data) => apiPost('/theaters', data),
    getAll: () => apiGet('/theaters'),
    getById: (id) => apiGet(`/theaters/${id}`),
    getByCity: (cityId) => apiGet(`/theaters/city/${cityId}`)
};

// ===== SCREEN APIs =====
const ScreenAPI = {
    add: (data) => apiPost('/screens', data),
    getAll: () => apiGet('/screens'),
    getById: (id) => apiGet(`/screens/${id}`),
    getByTheater: (theaterId) => apiGet(`/screens/theater/${theaterId}`)
};

// ===== SEAT APIs =====
const SeatAPI = {
    add: (data) => apiPost('/seats', data),
    getByScreen: (screenId) => apiGet(`/seats/screen/${screenId}`),
    getById: (id) => apiGet(`/seats/${id}`)
};

// ===== SHOW APIs =====
const ShowAPI = {
    add: (data) => apiPost('/shows', data),
    getAll: () => apiGet('/shows'),
    delete: (id) => apiDelete(`/shows/${id}`),
    getById: (id) => apiGet(`/shows/${id}`),
    getByMovie: (movieId) => apiGet(`/shows/movie/${movieId}`),
    getByMovieAndDate: (movieId, date) => apiGet(`/shows/movie/${movieId}/date?date=${date}`)
};

// ===== BOOKING APIs =====
const BookingAPI = {
    create: (data) => apiPost('/bookings', data),
    getById: (id) => apiGet(`/bookings/${id}`),
    getByUser: (userId) => apiGet(`/bookings/user/${userId}`),
    cancel: (id) => apiPut(`/bookings/${id}/cancel`),
    getAvailableSeats: (showId) => apiGet(`/bookings/show/${showId}/available-seats`)
};
