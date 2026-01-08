import { Link } from "react-router-dom";
import { useLocation } from "react-router-dom";
import { useState  } from "react";
import axios from "axios";
import { useNavigate } from "react-router-dom";
import { useEffect } from "react";

/*
A component to allow users to log into their online accounts. 
If logged in successfully, backend server provides a JWT to allow them to make 
requests to private endpoints.
*/

function AccountLoginC({setLoggedIn}) {

    const location = useLocation();
        const [username, setUsername] = useState('');
        const navigate = useNavigate();

        const [password, setPassword] = useState('');
        const [error, setError] = useState('');
        const [isLoading, setIsLoading] = useState(false);

        const fromAccountChoice = location.state?.fromAccountChoice;
        const fromOlbProfileCreation = location.state?.fromOlbProfileCreation;

        useEffect(() => {
        if (location.state?.username) {
            setUsername(location.state.username || '');
        }
    }, [location.state]);


    

    const  handleLogin = async (e) => {
        e.preventDefault();
        setError('');
        setIsLoading(true);
        try {
            const response = await axios.post('http://localhost:8080/ironbank/onlinebanking/login', {
                username: username,
                password: password
            });
            const {jwtToken, olBankingId} = response.data;

            localStorage.setItem('jwtToken', jwtToken);
            localStorage.setItem('olBankingId', olBankingId);
            setLoggedIn(true);
            console.log(jwtToken);
            navigate('/accDashboard');
        } catch (error) {
            if(error.response && error.response.status === 401) {
                setError('Invalid username or password.');
            } else {
                setError('An error occurred. Please try again.');
            }
            console.error('Login error:', error);
        } finally {
            setIsLoading(false);
        }
    };

    return (
        <div className="accountloginpageC">
            <h2>Account Login </h2>
            {(fromAccountChoice || fromOlbProfileCreation )&& (
                <div className="fromaccountchoice-message">
                    <p>Please log in to view your accounts.</p>
                </div>
            )}
            {error && <div className="error-message"><p>{error}</p></div>}
            <form onSubmit={handleLogin}>
                <div className="login-labels">
                <label>
                    Username: 
                    <input type="text" name="username"  value={username} onChange={(e) => setUsername(e.target.value)}/>
                </label>
                <label>
                    Password: 
                    <input type="password" name="password"
                     value={password} onChange={(e) => setPassword(e.target.value)} />
                </label>
                </div>
                <div className="login-btn">
                <button type="submit" disabled={isLoading}>{isLoading ? 'Logging in...' : 'Login'}</button>
                </div>
            </form>
            
        </div>
    );
}

export default AccountLoginC;