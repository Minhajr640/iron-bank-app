import {Navigate} from 'react-router-dom';

function ProtectedRoute({ children }) {
    const token = localStorage.getItem('jwtToken');

    if (!token) {
        return <Navigate to="/accountlogin" replace />;
    }
    
    return children;
}   

export default ProtectedRoute