import { useForm } from "react-hook-form"
import Dropdown from "../dropdownComponents/Dropdown/Dropdown";
import DropdownItem from "../dropdownComponents/DropdownItem/DropdownItem";
import { useNavigate } from "react-router-dom";
import { useState} from "react";
import { useEffect } from "react";
import api from "../../api/AxiosConfig";
import { FcCheckmark } from "react-icons/fc";


/*
A two part form that allows users to make balance transfer requests between their accounts. 
The first part involves putting in the transfer information and the second part asks to confirm
the transfer details. 
 */
function TransferformC() {

const {register, handleSubmit, formState: {errors}, setValue, watch } = useForm();
const navigate = useNavigate();


const [accounts, setAccounts] = useState([]);
const [loading, setLoading] = useState(true);
const [error, setError] = useState('');
const [step, setStep] = useState(1);
const [selectedFromAccount, setSelectedFromAccount] = useState(null);
const [selectedToAccount, setSelectedToAccount] = useState(null);
const [showSuccessBox, setShowSuccessBox]=useState(false);
const [successMessage, setSuccessMessage]=useState('');
const transferAmount = watch("transferAmount");

useEffect(() => {
    fetchAccounts();
}, []);

const fetchAccounts = async () => {
    try{
        const response = await api.get(`/ironbank/onlinebanking/dashboard`)

        const allAccounts = [
            ...(response.data.checkingAccounts || []).map(acc => ({...acc, type: 'checking' })),
            ...(response.data.savingsAccounts || []).map(acc => ({...acc, type: 'savings'}))
        ];

        setAccounts(allAccounts);
    } catch(err) {
        console.error('Error fetching accounts:', err);
        setError('Could not to load accounts');
    } finally {
        setLoading(false);
    }
};

const handleFromAccountSelect = (account) => {
    setSelectedFromAccount(account);
    setValue("accountToDebit", account.accountNumber);
};

const handleToAccountSelect = (account) => {
    setSelectedToAccount(account);
    setValue("accountToCredit", account.accountNumber);
};

const handleNext = () => {
    if(!selectedFromAccount) {
        setError('Please select an account to transfer from')
    }
    if(!selectedToAccount) {
        setError('Please select an account to transfer to');
        return;
    }
    if(!transferAmount || transferAmount <= 0) {
        setError('Please enter a valid transfer amount');
        return;
    }
    if(selectedFromAccount.accountNumber === selectedToAccount.accountNumber) {
        setError('Cannot transfer to the same account');
        return;
    }
    if(transferAmount > selectedFromAccount.availableBalance) {
        setError('Insufficient funds in the selected account');
        return;
    }

    setError('');
    setStep(2);
};

const handleBack = () => {
    setStep(1);
    setError('');
};

const onSubmit = async(data) => {
    try{
        const transferData = {
            accountToDebit: data.accountToDebit,
            accountToCredit: data.accountToCredit,
            transferAmount: parseFloat(data.transferAmount),
            dateTimeInitiated: new Date().toISOString(),
            confirmed: true
        };

        const response = await api.post('/ironbank/transfer/initiate', transferData);

        setSuccessMessage(response.data || 'Transfer completed successfully!');
        setShowSuccessBox(true);
    } catch (err) {
        console.error('Transfer error:', err);
        setError(err.response?.data || 'Transfer failed. Please try again.');
    }
};

const handleCloseSuccessBox =() => {
    setShowSuccessBox(false);
    navigate('/accDashboard');
}

if(loading) {
    return <div className="loading"> Loading your accounts...</div>;
}

if (accounts.length === 0) {
    return (
        <div className= "no-accounts">
            <p className="error-message">No accounts to transfer from.</p>
            <button onClick={() => navigate('/accDashboard')}>Go back</button>
        </div>
    );
}


return (
    <div className="transfer-form-container-large">

    <div className="transfer-form-container">
        <h2>Transfer Money</h2>
        {error && <div className="error-message"><p className="error-message">{error}</p></div>}
            <form onSubmit={handleSubmit(onSubmit)}>
                {step === 1 && (
                    <div className="form-step">
                        <div className="form-group" id="acc-select">
                            <label>From Account:</label>
                            <div className="highlight-accounts">
                            <Dropdown
                                buttonText={
                                    selectedFromAccount
                                    ? `${selectedFromAccount.type} - ${selectedFromAccount.accountNumber} ($${selectedFromAccount.availableBalance?.toFixed(2)})`
                                    : "Select an account to transfer from"
                                }
                                content={
                                    <>
                                        {accounts.map(account => (
                                            <DropdownItem
                                                key={account.accountId}
                                                onClick={() => handleFromAccountSelect(account)}
                                            >
                                                <div className="account-item">
                                                    <div className="account-type">{account.type} Account</div>
                                                    <div className="account-number"> Account: {account.accountNumber}</div>
                                                    <div className="account-balance">Available: ${account.availableBalance?.toFixed(2)}</div>
                                                </div>
                                            </DropdownItem>
                                        ))}
                                    </>
                                } showArrow={true}
                            /></div>
                            
                            <input type="hidden" {...register("accountToDebit", {required: true})}/>
                        </div>

                        <div className="form-group">
                            <div className="amount">
                            <label htmlFor="transferAmount">Transfer Amount:</label>
                            <div className="with-dollar-sign">
                            <span>$</span>
                            <input type="number" id="transferAmount" step="0.01" min="0.01" placeholder="Enter amount"
                            {...register("transferAmount", {
                                required: "Transfer amount is required",
                                min: {value:0.01, message: "Amount must be positive"}
                            })}
                            />
                            {errors.transferAmount && (
                                <p className="error-text">{errors.transferAmount.message}</p>
                            )}
                            </div>
                            </div>
                        </div>

                        <div className="form-group" id="acc-select">
                         
                         
                            <label>To Account:</label>
                               <div className="highlight-accounts">
                            <Dropdown
                            buttonText={selectedToAccount ? `${selectedToAccount.type} - ${selectedToAccount.accountNumber}` : "Select an account to transfer to"}
                            content={
                                <>
                                {accounts
                                .filter(acc => acc.accountNumber !== selectedFromAccount?.accountNumber)
                                .map(account => (
                                    <DropdownItem key={account.accountId} onClick={() => handleToAccountSelect(account)}>
                                    <div className="account-item">
                                        <div className="account-type">{account.type} Account</div>
                                        <div className="account-number"> Account: {account.accountNumber}</div>
                                    </div>
                                    </DropdownItem>
                                ))
                                }
                                </>
                            } showArrow={true}
                            /></div>
                              
                            <input type="hidden" {...register("accountToCredit", {required: true})}/>
                            
                         
                        </div>
                        <div className="transfer-buttons">
                            <button type="button" onClick={handleNext} className="next-btn">Next</button>
                            <button type="button" onClick={() => navigate('/accDashboard')}>Go back</button>
                        </div>
                    </div>
                )}

                {step === 2 && (
                    <>
                    {showSuccessBox && (
                        <div className="success-box" onClick={handleCloseSuccessBox}>
                            <div className="success-box-content" onClick={(e) => e.stopPropagation()}>
                            <div><FcCheckmark /></div>
                            <h2>Transfer Successful!</h2>
                            <p>{successMessage}</p>
                            <div className="transfer-buttons"> 
                            <button onClick={handleCloseSuccessBox}> Go to Dashboard</button>
                            </div>
                            </div>
                        </div>
                    )}
                    {!showSuccessBox && (
                    <div className="confirmation-step">
                        <h3>Confirm Transfer Details</h3>
                        <div className="confirmation-details">
                            <div className="detail-row">
                                <span className="label">Transfer From:</span>
                                <span className="value">
                                    {selectedFromAccount?.type} - {selectedFromAccount?.accountNumber}
                                    <br/>
                                    <p>Available: ${selectedFromAccount?.availableBalance?.toFixed(2)}</p>
                                </span>
                            </div>

                            <div className="detail-row">
                                <span className="label"> Amount:</span>
                                <span className="value amount">${parseFloat(transferAmount)?.toFixed(2)}</span>
                            </div>

                            <div className="detail-row">
                                <span className="label">Transfer To:</span>
                                <span className="value">{selectedToAccount?.type} - {selectedToAccount?.accountNumber}</span>
                            </div>
                        </div>
                        <div className="transfer-buttons">
                            <button type="submit" className="submit-btn">Submit</button>
                            <button type="button" onClick={handleBack} className="back-btn">Back</button>
                        </div>
                    </div>
                    )}
                    </>
                )}
            </form>
    </div>
    </div>
);
}
export default TransferformC