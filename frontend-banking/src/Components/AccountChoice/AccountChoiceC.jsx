import { useState } from "react";
import axios from "axios";
import { Link } from "react-router-dom";
import { useLocation } from "react-router-dom";
import { CiMoneyCheck1 } from "react-icons/ci";
import { MdSavings } from "react-icons/md";


/*
This is meant to be a page where users make a choice between checking and savings account. 
Once they pick one type of account, after processing, they are asked if they would also like to
add the opposite type of account. If they do not want the other type, a "skip" button is shown.
If users pick both types of account, "next" button is shown.
*/
function AccountChoiceC() {

    const location = useLocation();
    const username = location.state?.username;


    const [showSuccess, setShowSuccess] = useState(false);
    const [submitError, setSubmitError] = useState('');
    const [savingsSelected, setSavingsSelected] = useState(false);
    const [checkingSelected, setCheckingSelected] = useState(false);
    const [showSkip, setShowSkip] = useState(false);
    const [showNext, setShowNext] = useState(false);
    const [isLoading, setIsLoading] = useState(false);

        const onClick = (accCode) => {
        const profileId = localStorage.getItem('profileId');
        
        setIsLoading(true);

        const accCodeAndId = {
            accountCode: accCode,
            customerId: profileId
        }
            if(accCode === 505) setCheckingSelected(true);
            if(accCode === 606) setSavingsSelected(true);
        axios.post('http://localhost:8080/ironbank/accounts/new', accCodeAndId)
        .then(response => {
            console.log(response);

        setTimeout(() => {
                setIsLoading(false);
                setShowSuccess(true);
            
            setTimeout(() => {
                setShowSkip(true);
            }, 3000);

            const newCheckingState = accCode === 505 ? true : checkingSelected;
            const newSavingsState = accCode === 606 ? true : savingsSelected;

            if(newCheckingState && newSavingsState) {
                setShowNext(true);
            }
        }, 4500);


        }).catch(error => {
            console.log(error.message);
            setSubmitError(error.message);

            setTimeout(() => {
                setSubmitError('');
            }, 15000);
        })
    }


    return (
            <div className="acc-choice-viewable">
                <h3>What type of account would you like to open?</h3>
                <div className="acc-choice-btns">
                    <button disabled={checkingSelected} onClick={() => onClick(505)}><CiMoneyCheck1 className="symbol"/><span className="symbol-text">CHECKING</span></button>
                    <button disabled={savingsSelected} onClick={() => onClick(606)}><MdSavings className="symbol"/><span className="symbol-text">SAVINGS</span></button>
                </div>

                <div className="response-card">
                    {isLoading && (
                        <div className="loading-symbol">
                            <div className="loading-spinner"></div>
                            <p className="choice-text">Processing your request...</p>
                        </div>
                    )}
                {showSuccess && !isLoading && (
                    <div className="choice-responses">
                        <p className="choice-text">Success!</p>
                        {checkingSelected && !savingsSelected && <div>
                                            <p className="choice-text">Checking Account has been created!</p>
                                            <p className="choice-text">Would you like to add a savings account?</p>
                                            {showSkip && <div>
                                                <Link to="/accountlogin" state={{username: username, fromAccountChoice: true}}>
                                                <button>Skip</button>
                                                </Link> 
                                            </div>}
                                        </div>
                        }
                        {savingsSelected && !checkingSelected && 
                        <div className="choices-selected"> 
                            <p className="choice-text">Savings Account has been created!</p>
                            <p className="choice-text">Would you like to add a checking account?</p>
                            {showSkip && (
                            <div className="choice-skip-btn">
                                <Link to="/accountlogin" state={{username: username, fromAccountChoice: true}}>
                                <button>Skip</button>
                                </Link>
                            </div>)}
                        </div>
                        }
                    </div>
                )}

                {submitError && (
                    <div className="error-message">
                        <p className="choice-text">{submitError}</p>
                    </div>
                    )}
                {showNext && (
                    <div className="choice-next-btn">
                    <Link to="/accountlogin" state={{username: username, fromAccountChoice: true}}>
                    <button>Next</button>
                    </Link></div>)}
                </div>
        </div>
    );

}

export default AccountChoiceC;