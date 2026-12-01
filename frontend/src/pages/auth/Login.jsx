
import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { loginUser, registerUser } from "../../services/authService";
import "./login.css";
import PasswordInput from "../../components/PasswordInput";

function Login() {
    const navigate = useNavigate();

    const [isRegister, setIsRegister] = useState(false);
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");

    const [lockoutUntil, setLockoutUntil] = useState(null);
    const [remainingSeconds, setRemainingSeconds] = useState(0);

    // Live countdown
    useEffect(() => {
        if (!lockoutUntil) return;

        const updateCountdown = () => {
            const remaining = Math.max(
                0,
                Math.ceil((lockoutUntil - Date.now()) / 1000)
            );

            setRemainingSeconds(remaining);

            if (remaining === 0) {
                setLockoutUntil(null);
            }
        };

        updateCountdown();

        const timer = setInterval(updateCountdown, 1000);

        return () => clearInterval(timer);
    }, [lockoutUntil]);

    // Format countdown as MM:SS
    const formatCountdown = (seconds) => {
        const minutes = Math.floor(seconds / 60);
        const remaining = seconds % 60;

        return `${String(minutes).padStart(2, "0")}:${String(
            remaining
        ).padStart(2, "0")}`;
    };

    // Switch between Sign In and Create Account
    const switchMode = () => {
        setIsRegister(!isRegister);
        setEmail("");
        setPassword("");
        setError("");
        setSuccess("");
    };

    const handleSubmit = async (e) => {
        e.preventDefault();

        if (!isRegister && remainingSeconds > 0) {
            return;
        }

        setError("");
        setSuccess("");
        setLoading(true);

        try {
            if (isRegister) {
                await registerUser(email, password);

                setSuccess(
                    "Account created successfully. You can now sign in."
                );

                setEmail("");
                setPassword("");
                setIsRegister(false);

            } else {
                const data = await loginUser(email, password);

                // Session authentication: remove any old JWT
                localStorage.removeItem("accessToken");

                // Retain these temporarily if other frontend pages use them
                localStorage.setItem("role", data.role);
                localStorage.setItem("userId", data.id);
                localStorage.setItem("email", data.email);

                // Clear any previous countdown
                setLockoutUntil(null);
                setRemainingSeconds(0);

                if (data.role === "ADMIN") {
                    navigate("/admin/dashboard");
                } else if (data.role === "TEACHER") {
                    navigate("/teacher/dashboard");
                } else if (data.role === "STUDENT") {
                    navigate("/student/dashboard");
                } else {
                    setError("Unknown user role.");
                }
            }

        } catch (err) {
            console.error(err);

            const status = err.response?.status;

            if (status === 429) {
                // Read Retry-After response header
                const retryAfterHeader =
                    err.response?.headers?.["retry-after"] ??
                    err.response?.headers?.get?.("Retry-After");

                const retryAfter = Number(retryAfterHeader);

                // Backend lockout duration is 15 minutes
                const seconds =
                    Number.isFinite(retryAfter) && retryAfter > 0
                        ? retryAfter
                        : 900;

                setLockoutUntil(Date.now() + seconds * 1000);
                setRemainingSeconds(seconds);

                setError(
                    "Too many failed login attempts. Please wait before trying again."
                );

            } else if (err.response?.data?.message) {
                setError(err.response.data.message);

            } else if (err.response?.data) {
                setError(
                    typeof err.response.data === "string"
                        ? err.response.data
                        : "Something went wrong."
                );

            } else {
                setError(
                    isRegister
                        ? "Unable to create account."
                        : "Invalid email or password."
                );
            }

        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="login-page">

            {/* LEFT SIDE */}
            <div className="login-brand">
                <div className="brand-content">

                    <div className="brand-icon">🎓</div>

                    <h1>School Management System</h1>

                    <p>
                        Manage students, teachers, classes,
                        examinations and more from one place.
                    </p>

                    <div className="brand-footer">
                        Simple. Secure. Organized.
                    </div>

                </div>
            </div>

            {/* RIGHT SIDE */}
            <div className="login-section">
                <div className="login-card">

                    <div className="login-header">
                        <h2>
                            {isRegister ? "Create Account" : "Welcome Back"}
                        </h2>

                        <p>
                            {isRegister
                                ? "Create your student account"
                                : "Sign in to your account"}
                        </p>
                    </div>

                    <form onSubmit={handleSubmit}>

                        {/* EMAIL */}
                        <div className="form-group">
                            <label htmlFor="email">
                                Email Address
                            </label>

                            <input
                                id="email"
                                type="email"
                                placeholder="Enter your email"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                required
                            />
                        </div>

                        {/* PASSWORD */}
                        <div className="form-group">
                            <label htmlFor="password">
                                Password
                            </label>

                            <PasswordInput
                                id="password"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                placeholder="Enter your password"
                                required
                                minLength={8}
                            />
                        </div>

                        {/* ERROR */}
                        {error && (
                            <div className="login-error" role="alert">
                                {error}
                            </div>
                        )}

                        {/* LIVE COUNTDOWN */}
                        {!isRegister && remainingSeconds > 0 && (
                            <div
                                className="login-lockout"
                                aria-live="polite"
                            >
                                <span>Please try again in</span>

                                <strong>
                                    {formatCountdown(remainingSeconds)}
                                </strong>
                            </div>
                        )}

                        {/* SUCCESS */}
                        {success && (
                            <div className="login-success">
                                {success}
                            </div>
                        )}

                        {/* SUBMIT */}
                        <button
                            type="submit"
                            className="login-button"
                            disabled={
                                loading ||
                                (!isRegister && remainingSeconds > 0)
                            }
                        >
                            {loading
                                ? isRegister
                                    ? "Creating Account..."
                                    : "Signing In..."
                                : !isRegister && remainingSeconds > 0
                                    ? `Try Again in ${formatCountdown(remainingSeconds)}`
                                    : isRegister
                                        ? "Create Account"
                                        : "Sign In"}
                        </button>

                    </form>

                    {/* SWITCH MODE */}
                    <div className="auth-switch">
                        {isRegister ? (
                            <>
                                <span>Already have an account?</span>

                                <button
                                    type="button"
                                    onClick={switchMode}
                                >
                                    Sign In
                                </button>
                            </>
                        ) : (
                            <>
                                <span>Don't have an account?</span>

                                <button
                                    type="button"
                                    onClick={switchMode}
                                >
                                    Create Account
                                </button>
                            </>
                        )}
                    </div>

                    <div className="login-footer">
                        School Management System
                    </div>

                </div>
            </div>

        </div>
    );
}

export default Login;