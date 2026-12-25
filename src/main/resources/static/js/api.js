/* ============================================================================
   PlacementPortal - Shared API Client, Auth Session & UI Utilities
   ============================================================================ */

const PP = (() => {
    const STORAGE_KEY = 'pp_session';
    const API_BASE = ''; // Same origin (Spring Boot serves static files + /api/**)

    function getSession() {
        try {
            const raw = localStorage.getItem(STORAGE_KEY);
            return raw ? JSON.parse(raw) : null;
        } catch {
            return null;
        }
    }

    function setSession(data) {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(data));
    }

    function clearSession() {
        localStorage.removeItem(STORAGE_KEY);
    }

    function logout(redirectUrl = 'login.html') {
        clearSession();
        window.location.href = redirectUrl;
    }

    function requireAuth(expectedRole) {
        const session = getSession();
        if (!session || !session.token) {
            window.location.href = 'login.html';
            return null;
        }
        if (expectedRole && session.role !== expectedRole) {
            window.location.href = session.role === 'ROLE_ADMIN'
                ? 'admin-dashboard.html'
                : 'student-dashboard.html';
            return null;
        }
        return session;
    }

    async function request(path, options = {}) {
        const session = getSession();
        const headers = new Headers(options.headers || {});
        const isFormData = options.body instanceof FormData;

        if (!isFormData && options.body && !headers.has('Content-Type')) {
            headers.set('Content-Type', 'application/json');
        }
        if (session && session.token && !options.skipAuth) {
            headers.set('Authorization', `Bearer ${session.token}`);
        }

        const res = await fetch(`${API_BASE}${path}`, {
            ...options,
            headers
        });

        if (res.status === 401 && !options.skipAuthRedirect) {
            clearSession();
            showToast('Session expired or invalid. Please login again.', 'warning');
            setTimeout(() => { window.location.href = 'login.html'; }, 800);
            throw new Error('Unauthorized');
        }

        const contentType = res.headers.get('content-type') || '';
        const isJson = contentType.includes('application/json');
        const payload = isJson ? await res.json().catch(() => null) : await res.text().catch(() => '');

        if (!res.ok) {
            let msg = `Request failed (${res.status})`;
            if (payload && typeof payload === 'object') {
                if (payload.error) {
                    msg = payload.error;
                } else if (payload.message) {
                    msg = payload.message;
                } else {
                    const fieldErrors = Object.values(payload).filter(Boolean);
                    if (fieldErrors.length) msg = fieldErrors.join(' | ');
                }
            } else if (typeof payload === 'string' && payload.trim()) {
                msg = payload;
            }
            const err = new Error(msg);
            err.status = res.status;
            err.data = payload;
            throw err;
        }

        return payload;
    }

    async function downloadFile(path, fallbackFileName = 'resume.pdf') {
        const session = getSession();
        const headers = {};
        if (session && session.token) {
            headers['Authorization'] = `Bearer ${session.token}`;
        }
        const res = await fetch(`${API_BASE}${path}`, { headers });
        if (!res.ok) {
            const errJson = await res.json().catch(() => null);
            throw new Error(errJson?.error || errJson?.message || `Download failed (${res.status})`);
        }
        const disposition = res.headers.get('Content-Disposition') || '';
        const match = disposition.match(/filename="?([^"]+)"?/i);
        const fileName = match ? match[1] : fallbackFileName;
        const blob = await res.blob();
        const url = URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = fileName;
        document.body.appendChild(a);
        a.click();
        a.remove();
        setTimeout(() => URL.revokeObjectURL(url), 1000);
    }

    function escapeHtml(value) {
        if (value === null || value === undefined) return '';
        return String(value)
            .replace(/&/g, '&amp;')
            .replace(/</g, '&lt;')
            .replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;')
            .replace(/'/g, '&#39;');
    }

    function formatDate(dateStr) {
        if (!dateStr) return '—';
        try {
            const d = new Date(dateStr);
            if (isNaN(d.getTime())) return escapeHtml(dateStr);
            return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
        } catch {
            return escapeHtml(dateStr);
        }
    }

    function formatDateTime(dateStr) {
        if (!dateStr) return '—';
        try {
            const d = new Date(dateStr);
            if (isNaN(d.getTime())) return escapeHtml(dateStr);
            return d.toLocaleString('en-IN', {
                day: '2-digit', month: 'short', year: 'numeric',
                hour: '2-digit', minute: '2-digit'
            });
        } catch {
            return escapeHtml(dateStr);
        }
    }

    function formatBytes(bytes) {
        if (!bytes && bytes !== 0) return '—';
        if (bytes < 1024) return `${bytes} B`;
        if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
        return `${(bytes / (1024 * 1024)).toFixed(2)} MB`;
    }

    function statusBadge(status) {
        const s = String(status || '').toUpperCase();
        const label = escapeHtml(s.replace(/_/g, ' '));
        const map = {
            APPLIED: 'pp-badge-info',
            SHORTLISTED: 'pp-badge-primary',
            INTERVIEW_SCHEDULED: 'pp-badge-warning',
            SELECTED: 'pp-badge-success',
            REJECTED: 'pp-badge-danger',
            WITHDRAWN: 'pp-badge-neutral',
            UPCOMING: 'pp-badge-info',
            ONGOING: 'pp-badge-primary',
            COMPLETED: 'pp-badge-success',
            CANCELLED: 'pp-badge-danger',
            ACTIVE: 'pp-badge-success',
            INACTIVE: 'pp-badge-danger'
        };
        return `<span class="pp-badge ${map[s] || 'pp-badge-neutral'}">${label}</span>`;
    }

    function showToast(message, type = 'info') {
        let container = document.getElementById('pp-toast-container');
        if (!container) {
            container = document.createElement('div');
            container.id = 'pp-toast-container';
            container.setAttribute('aria-live', 'polite');
            document.body.appendChild(container);
        }
        const iconMap = {
            success: 'bi-check-circle-fill',
            error: 'bi-exclamation-triangle-fill',
            warning: 'bi-exclamation-circle-fill',
            info: 'bi-info-circle-fill'
        };
        const toast = document.createElement('div');
        toast.className = `pp-toast ${type}`;
        toast.innerHTML = `<i class="bi ${iconMap[type] || iconMap.info}"></i><span>${escapeHtml(message)}</span>`;
        container.appendChild(toast);
        setTimeout(() => {
            toast.style.opacity = '0';
            toast.style.transition = 'opacity 0.25s ease';
            setTimeout(() => toast.remove(), 260);
        }, 3800);
    }

    function blankToNull(value) {
        if (value === null || value === undefined) return null;
        const trimmed = String(value).trim();
        return trimmed === '' ? null : trimmed;
    }

    function initValidationA11y() {
        // Sync ARIA aria-invalid with native :user-invalid state
        const syncAria = (el) => {
            if (el && typeof el.matches === 'function' && (el.tagName === 'INPUT' || el.tagName === 'SELECT' || el.tagName === 'TEXTAREA')) {
                try {
                    el.setAttribute('aria-invalid', el.matches(':user-invalid') ? 'true' : 'false');
                } catch {
                    // Older browser fallback handled below
                }
            }
        };
        document.addEventListener('blur', (e) => syncAria(e.target), true);
        document.addEventListener('input', (e) => {
            if (e.target && e.target.hasAttribute && e.target.hasAttribute('aria-invalid')) {
                syncAria(e.target);
            }
        });

        // WeakMap fallback for browsers without :user-invalid support
        if (window.CSS && CSS.supports && CSS.supports('selector(:user-invalid)')) return;
        const dirty = new WeakMap();
        const update = (el) => {
            if (!el || !el.checkValidity) return;
            const valid = el.checkValidity();
            el.classList.toggle('user-invalid-fallback', !valid);
            el.classList.toggle('user-valid-fallback', valid);
            el.setAttribute('aria-invalid', valid ? 'false' : 'true');
        };
        document.addEventListener('input', (e) => {
            const el = e.target;
            if (!el?.checkValidity) return;
            const s = dirty.get(el) || { interacted: false, blurred: false };
            s.interacted = true;
            dirty.set(el, s);
            if (s.blurred) update(el);
        });
        document.addEventListener('blur', (e) => {
            const el = e.target;
            if (!el?.checkValidity) return;
            const s = dirty.get(el) || { interacted: false, blurred: false };
            s.blurred = true;
            dirty.set(el, s);
            if (s.interacted) update(el);
        }, true);
    }

    initValidationA11y();

    return {
        getSession,
        setSession,
        clearSession,
        logout,
        requireAuth,
        request,
        downloadFile,
        escapeHtml,
        formatDate,
        formatDateTime,
        formatBytes,
        statusBadge,
        showToast,
        blankToNull
    };
})();
