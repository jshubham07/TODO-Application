const API_BASE_URL = "http://localhost:8080/api";

const TodoApi = (() => {
    const TOKEN_KEY = "todo_jwt_token";
    const USER_KEY = "todo_user";

    function getToken() {
        return localStorage.getItem(TOKEN_KEY);
    }

    function getUser() {
        const raw = localStorage.getItem(USER_KEY);
        return raw ? JSON.parse(raw) : null;
    }

    function setAuth(authData) {
        localStorage.setItem(TOKEN_KEY, authData.token);
        localStorage.setItem(USER_KEY, JSON.stringify(authData.user));
    }

    function clearAuth() {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
    }

    function redirectToLogin() {
        clearAuth();
        if (!location.pathname.endsWith("login.html")) {
            location.href = "login.html";
        }
    }

    function buildQuery(params = {}) {
        const query = new URLSearchParams();
        Object.entries(params).forEach(([key, value]) => {
            if (value !== undefined && value !== null && value !== "") {
                query.append(key, value);
            }
        });
        const text = query.toString();
        return text ? `?${text}` : "";
    }

    async function request(path, options = {}) {
        const token = getToken();
        const headers = {
            "Accept": "application/json",
            ...(options.body ? {"Content-Type": "application/json"} : {}),
            ...(token ? {"Authorization": `Bearer ${token}`} : {}),
            ...(options.headers || {})
        };

        const response = await fetch(`${API_BASE_URL}${path}`, {
            ...options,
            headers,
            body: options.body && typeof options.body !== "string" ? JSON.stringify(options.body) : options.body
        });

        const contentType = response.headers.get("content-type") || "";
        const payload = contentType.includes("application/json") ? await response.json() : null;

        if (response.status === 401) {
            redirectToLogin();
            throw new Error(payload?.message || "Session expired. Please login again.");
        }
        if (!response.ok || payload?.success === false) {
            throw new Error(payload?.message || `Request failed with status ${response.status}`);
        }
        return payload;
    }

    return {
        buildQuery,
        request,
        getToken,
        getUser,
        setAuth,
        clearAuth,
        redirectToLogin
    };
})();
