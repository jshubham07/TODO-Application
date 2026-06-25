const TodoValidation = (() => {
    const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    function setError(name, message) {
        const element = document.querySelector(`[data-error-for="${name}"]`);
        if (element) {
            element.textContent = message || "";
        }
    }

    function clearErrors() {
        document.querySelectorAll(".field-error").forEach((element) => {
            element.textContent = "";
        });
    }

    function validateLogin(values) {
        clearErrors();
        let valid = true;
        if (!emailPattern.test(values.email || "")) {
            setError("email", "Enter a valid email address.");
            valid = false;
        }
        if (!values.password) {
            setError("password", "Password is required.");
            valid = false;
        }
        return valid;
    }

    function validateSignup(values) {
        clearErrors();
        let valid = validateLogin(values);
        if (!values.fullName || values.fullName.trim().length < 2) {
            setError("fullName", "Full name is required.");
            valid = false;
        }
        if ((values.password || "").length < 8) {
            setError("password", "Password must be at least 8 characters.");
            valid = false;
        }
        if (values.password !== values.confirmPassword) {
            setError("confirmPassword", "Passwords must match.");
            valid = false;
        }
        return valid;
    }

    function validateTask(values) {
        clearErrors();
        if (!values.title || values.title.trim().length === 0) {
            setError("taskTitle", "Task title is required.");
            return false;
        }
        if (values.title.length > 150) {
            setError("taskTitle", "Task title must be at most 150 characters.");
            return false;
        }
        return true;
    }

    function passwordStrength(password) {
        let score = 0;
        if ((password || "").length >= 8) score += 25;
        if (/[A-Z]/.test(password || "")) score += 25;
        if (/[0-9]/.test(password || "")) score += 25;
        if (/[^A-Za-z0-9]/.test(password || "")) score += 25;
        return score;
    }

    return {
        validateLogin,
        validateSignup,
        validateTask,
        passwordStrength,
        clearErrors
    };
})();
