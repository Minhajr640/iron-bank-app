
import { useNavigate } from "react-router-dom";
import { useEffect, useState } from "react";
import api from "../../api/AxiosConfig";
import { Link } from "react-router-dom";

/*A component that is meant to be the dashboard page users are navigated to after loggin in.
The api call here expects a dashboardRO from the backend which contains list of accounts.
The dahsboard also includes a button to allow transferring funds between accounts.
*/
function AccDashboardC({setLoggedIn}) {

    const navigate = useNavigate();
    const [dashboardData, setDashboardData] =useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [additionalDetails, setAdditionalDetails] = useState(null);

    const toggleAdditionalDetails = (accountId) => {
        setAdditionalDetails(prev => prev === accountId ? null : accountId);
    }
     
    const allAccounts = dashboardData ? [
        ...(dashboardData.checkingAccounts || []).map(acc => ({
            ...acc, 
            type: 'checking'
        })),
        ...(dashboardData.savingsAccounts || []).map(acc => ({
            ...acc, 
            type: 'savings'
        }))
    ] : [];

    useEffect(() => {

        const token = localStorage.getItem('jwtToken');
        if (!token) {
            navigate('/accountlogin');
            return;
        }

        fetchDashboardData();
    }, [navigate]);

    const fetchDashboardData = async () => {
        try {
            const response = await api.get("/ironbank/onlinebanking/dashboard");
            setDashboardData(response.data);
        } catch (error) {
            console.error('Could not get dashboard data', error)
            setError('Failed to load data');
        } finally {
            setLoading(false);
        }
    };

    const handleLogout = () => {
        localStorage.removeItem('jwtToken');
        localStorage.removeItem('olBankingId');
        setLoggedIn(false);
        navigate('/accountlogin');
    }

    if (loading) {
        return <div>Loading...</div>;
    }

    if (error) {
        return <div>{error}</div>
    }

    return (
    <>
    <div>   
        <div className="welcome-name">
            <h1>Welcome, {dashboardData?.name}!</h1>
        </div>
        <br/>
        <br/>



        <div className="account-lists">
            <div className="checking-list">
            <h2>Checking Accounts</h2>
                {dashboardData?.checkingAccounts?.length > 0 ? (
                    <div>
                        {dashboardData.checkingAccounts.map(account => (
                        <div key={account.accountId} className="account-info-full">

                            <div className="account-info-summary">
                                <h3>Checking Account</h3>
                                <p>Account Number: {account.accountNumber}</p>
                                <p>Available Balance: ${account.availableBalance.toFixed(2)}</p>
                                <div className="dashboard-buttons">
                                <button onClick={() => toggleAdditionalDetails(account.accountId)}>
                                    {additionalDetails === account.accountId ? 'Hide Details' : 'Details'}</button>
                                <Link to={`/transactions/${account.accountNumber}`} state={{accounts: allAccounts}}>
                                <button type="button">Transactions</button>
                                </Link>
                                </div>
                            </div>
                            {additionalDetails === account.accountId && (
                            <div className="account-add-details">
                                <p>Total Balance: ${account.totalBalance.toFixed(2)}</p>
                                <p>Pending Credit: ${account.pendingCredit.toFixed(2)}</p>
                                <p>Pending Debit: ${account.pendingDebit.toFixed(2)}</p>
                                <p>Account Status: {account.accountStatus}</p>
                                <p>Overdraft Limit: ${account.overdraftLimit.toFixed(2)} </p>
                                <p>Opened: {new Date(account.creationDate).toLocaleDateString()}</p>
                            </div>
                            )}
                        </div>
                        ))}
                    </div>
                ) : (
                    <p>No checking accounts found</p>
                )}
            </div>


            <div className="savings-list">
            <h2>Savings Accounts</h2>
            {dashboardData?.savingsAccounts?.length>0 ? (
                <div>
                    {dashboardData.savingsAccounts.map(account => (
                        <div key={account.accountId}>

                            <div className="account-info-summary"> 
                                <h3>Savings Account</h3>
                                <p>Account Number: {account.accountNumber}</p>
                                <p>Available Balance: ${account.availableBalance.toFixed(2)}</p>
                                <div className="dashboard-buttons">
                                <button onClick={() => toggleAdditionalDetails(account.accountId)}>
                                    {additionalDetails === account.accountId ? 'Hide Details' : 'Details'}</button>
                                <Link to={`/transactions/${account.accountNumber}`} state={{accounts: allAccounts}}>
                                <button type="button">Transactions</button>
                                </Link>
                                </div>
                            </div>
                            {additionalDetails === account.accountId && (
                            <div className="account-add-details">
                                <p>Total Balance: ${account.totalBalance.toFixed(2)}</p>
                                <p>Pending Credit: ${account.pendingCredit.toFixed(2)}</p>
                                <p>Pending Debit: ${account.pendingDebit.toFixed(2)}</p>
                                <p>Account Status: {account.accountStatus}</p>
                                <p>Interest Rate: {account.annualInterestRate}%</p>
                                <p>Accrued Interest: ${account.accruedInterest.toFixed(2)}</p>
                                <p>Opened: {new Date(account.creationDate).toLocaleDateString()}</p>
                            </div>
                            )}
                        </div>
                    ))}
                </div>
            ) : (
                <p>No savings accounts</p>
            )}
            </div>
        </div>
    </div>
        <div className="dashboard-buttons">
        <Link to="/transferform">
        <button>Transfer Money</button>
        </Link>
        <button onClick={handleLogout}>Logout</button>
        </div>
    </>
    )
}

export default AccDashboardC