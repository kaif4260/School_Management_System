
import { useEffect, useState } from "react";
import { Navigate } from "react-router-dom";
import api from "../services/api";

function ProtectedRoute({ children, allowedRole, allowedRoles }) {
    const [loading, setLoading] = useState(true);
    const [userRole, setUserRole] = useState(null);
    const [authenticated, setAuthenticated] = useState(false);

    // Support both allowedRole and allowedRoles
    const roles = allowedRoles || (allowedRole ? [allowedRole] : []);

    useEffect(() => {
        const verifySession = async () => {
            try {
                const response = await api.get("/api/auth/me");

                setUserRole(response.data.role);
                setAuthenticated(true);
            } catch (error) {
                setAuthenticated(false);
            } finally {
                setLoading(false);
            }
        };

        verifySession();
    }, []);

    if (loading) {
        return <div>Verifying session...</div>;
    }

    // No valid server-side session
    if (!authenticated) {
        return <Navigate to="/login" replace />;
    }

    // Authenticated, but role is not allowed
    if (roles.length > 0 && !roles.includes(userRole)) {
        if (userRole === "ADMIN") {
            return <Navigate to="/admin/dashboard" replace />;
        }

        if (userRole === "TEACHER") {
            return <Navigate to="/teacher/dashboard" replace />;
        }

        if (userRole === "STUDENT") {
            return <Navigate to="/student/dashboard" replace />;
        }

        return <Navigate to="/login" replace />;
    }

    return children;
}

export default ProtectedRoute;