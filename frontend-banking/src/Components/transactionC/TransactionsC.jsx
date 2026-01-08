import { useState } from "react";
import { useParams } from "react-router-dom";
import { useEffect } from "react";
import { useNavigate } from "react-router-dom";
import api from "../../api/AxiosConfig";
import { useLocation } from "react-router-dom";
import Dropdown from "../dropdownComponents/Dropdown/Dropdown";
import DropdownItem from "../dropdownComponents/DropdownItem/DropdownItem";
import { Link } from "react-router-dom";

/* 
A component that can be navigated to from the dashboard page. It allows users to see the transactions
on the selected account and there is a dropdown list at the top that allows users to selecte other accounts.
*/
function TransactionsC() {

    const [transactionsOf, setTransactionsOf] = useState([]);
    const [loading, setLoading] = useState(true);
    const { accountNumber } = useParams();
    const [error, setError] = useState('');
    const navigate = useNavigate();
    const [selectedAccount, setSelectedAccount] = useState();

    const location = useLocation();
    const  passedAccounts = location.state?.accounts;
    const [accounts, setAccounts] = useState([]);
 

    useEffect(() => {
        if(passedAccounts && passedAccounts.length > 0) {
            setAccounts(passedAccounts);
            if(accountNumber) {
                setSelectedAccount(accountNumber);
            }
            else if (passedAccounts[0]) {
                setSelectedAccount(passedAccounts[0].accountNumber);
            }
        } else {
            fetchAccounts();
        }
    }, [passedAccounts, accountNumber]);




    useEffect(() => {
        if(selectedAccount) {
            fetchTransactions(selectedAccount);
        }
    }, [selectedAccount]);


        const fetchAccounts = async () => {
        try {
            const olBankingId = localStorage.getItem('olBankingId');
            const response = await api.get(`/ironbank/onlinebanking/dashboard/${olBankingId}`);
            
            const allAccounts = [
                ...(response.data.checkingAccounts || []).map(acc => ({
                    ...acc, 
                    type: 'checking'
                })),
                ...(response.data.savingsAccounts || []).map(acc => ({
                    ...acc, 
                    type: 'savings'
                }))
            ];
            setAccounts(allAccounts);

            if (accountNumber) {
                setSelectedAccount(allAccounts[0].accountNumber);
            } else if (allAccounts.length > 0) {
                setSelectedAccount(allAccounts[0].accountNumber);
            }

        } catch (err) {
            console.error('Error fetching accounts:', err);
            setError('Could not load accounts')
        }
    };

    const fetchTransactions = async (accountNumber) => {
        try{
            setLoading(true);
        const response = await api.get(`/ironbank/accounts/transactions/${accountNumber}`)
        setTransactionsOf(response.data || []);
        console.log(transactionsOf);
    } catch(err) {
        console.error('Error fetching transactions:', err);
        setError('Could not load transactions');
    } finally {
        setLoading(false);
    }
    };

    const handleAccountChange = (newAccountNumber) => {
        setSelectedAccount(newAccountNumber);
        navigate(`/transactions/${newAccountNumber}`, { 
            state: { accounts: accounts } 
        });
    };

    const pendingTrans = transactionsOf.filter(t => t.status=== 'pending');
    const completedTrans = transactionsOf.filter(t => t.status === 'completed');

    if (loading) {
        return <div>Loading transactions...</div>;
    }

    if(error) {
        return (
            <div>
                <p>{error}</p>
                <button onClick={() => navigate('/accDashboard')}>Go back</button>
            </div>
        );
    }

    const renderTransaction = (transaction, index) => (
        <tr key={transaction.transactionId || index} className="transaction-line">
            <td className="transaction-date">{new Date(transaction.date).toLocaleDateString()}</td>
            <td>${Math.abs(transaction.amount).toFixed(2)}</td>
            <td>{transaction.description || "N/A"}</td>
            <td> ${transaction.newTotalBalance?.toFixed(2)}</td>
        </tr>
        );
    


    return(
        <div className="transaction-page">
            <h2>Transaction History</h2>
            {accounts.length > 0 && (
                <Dropdown 
                    buttonText={
                        accounts.find(acc => acc.accountNumber === selectedAccount)
                            ? `${accounts.find(acc => acc.accountNumber === selectedAccount).type} - ${selectedAccount} ($${accounts.find(acc => acc.accountNumber === selectedAccount).availableBalance?.toFixed(2)})`
                            : `Account: ${selectedAccount}`
                    }
                    content={
                        <>
                            {accounts
                                .filter(acc => acc.accountNumber !== selectedAccount)
                                .map(account => (
                                    <DropdownItem 
                                        key={account.accountId} 
                                        onClick={() => handleAccountChange(account.accountNumber)}
                                    >
                                        <div className="account-item">
                                            <div className="account-type">{account.type} Account</div>
                                            <div className="account-number">Account: {account.accountNumber}</div>
                                            <div className="account-balance">Available: ${account.availableBalance?.toFixed(2)}</div>
                                        </div>
                                    </DropdownItem>
                                ))
                            }
                        </>
                    } 
                    showArrow={true}
                />
            )}

        <div className="pending-transactions">
            <h3>Pending Transactions</h3>
            {pendingTrans.length > 0 ? (
            <table className="transaction-table">
            <thead className="table-header">
            <tr className="transaction-header">
                <th>Date</th>
                <th>Amount</th>
                <th>Description</th>
                <th>Total Balance</th>
            </tr>
            </thead>
            <tbody>
            
                    {pendingTrans.map((transaction, index) => renderTransaction(transaction, index))}
            </tbody>
            </table>
            ) : (
                <p>No pending transactions</p>
            )}
        
        </div>

        <div className="completed-transactions">
            <h3> Recent Transactions</h3>
            {completedTrans.length > 0 ? (
            <table className="transaction-table">
                <thead className="table-header">
                    <tr>
                        <th>Date</th>
                        <th>Amount</th>
                        <th>Description</th>
                        <th>Total Balance</th>
                    </tr>
                </thead>
                <tbody className="table-body">
                        {completedTrans.map((transaction, index) => renderTransaction(transaction, index))}
                </tbody>
            </table>
            ) : (
                <p>No transactions</p>
            )}
        </div>
        <div className="transactions-dashboard-button">
        <Link to="/accDashboard">
            <button>Dashboard</button>
        </Link>
        </div>
        </div>
    );
}
export default TransactionsC