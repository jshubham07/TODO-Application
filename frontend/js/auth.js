document.addEventListener("DOMContentLoaded", () => {
    const loginForm = document.getElementById("loginForm");
    const signupForm = document.getElementById("signupForm");

    if (TodoApi.getToken() && (loginForm || signupForm)) {
        location.href = "dashboard.html";
        return;
    }

    document.querySelectorAll(".toggle-password").forEach((button) => {
        button.addEventListener("click", () => {
            const input = document.getElementById(button.dataset.target);
            const icon = button.querySelector("i");
            input.type = input.type === "password" ? "text" : "password";
            icon.className = input.type === "password" ? "fa-regular fa-eye" : "fa-regular fa-eye-slash";
        });
    });

    const passwordInput = document.getElementById("password");
    const strength = document.getElementById("passwordStrength");
    if (passwordInput && strength) {
        passwordInput.addEventListener("input", () => {
            const score = TodoValidation.passwordStrength(passwordInput.value);
            strength.style.width = `${score}%`;
            strength.style.background = score < 50 ? "#ef4444" : score < 75 ? "#f59e0b" : "#10b981";
        });
    }

    if (loginForm) {
        loginForm.addEventListener("submit", async (event) => {
            event.preventDefault();
            const values = formValues(loginForm);
            if (!TodoValidation.validateLogin(values)) return;
            await submitAuth("/auth/login", values, "loginButton", "loginMessage");
        });
    }

    if (signupForm) {
        signupForm.addEventListener("submit", async (event) => {
            event.preventDefault();
            const values = formValues(signupForm);
            if (!TodoValidation.validateSignup(values)) return;
            await submitAuth("/auth/signup", values, "signupButton", "signupMessage");
        });
    }
});

function formValues(form) {
    return Object.fromEntries(new FormData(form).entries());
}

async function submitAuth(path, values, buttonId, messageId) {
    const button = document.getElementById(buttonId);
    const message = document.getElementById(messageId);
    setLoading(button, true);
    message.textContent = "";
    message.classList.remove("success");
    try {
        const response = await TodoApi.request(path, {method: "POST", body: values});
        TodoApi.setAuth(response.data);
        message.textContent = response.message;
        message.classList.add("success");
        TodoNotifications.show(response.message);
        setTimeout(() => location.href = "dashboard.html", 450);
    } catch (error) {
        message.textContent = error.message;
        TodoNotifications.show(error.message, "error");
    } finally {
        setLoading(button, false);
    }
}

function setLoading(button, loading) {
    const text = button.querySelector(".button-text");
    const loader = button.querySelector(".button-loader");
    button.disabled = loading;
    text.classList.toggle("hidden", loading);
    loader.classList.toggle("hidden", !loading);
}
