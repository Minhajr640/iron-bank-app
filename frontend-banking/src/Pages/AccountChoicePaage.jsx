
import AccountChoiceC from "../Components/AccountChoice/AccountChoiceC";
import { useEffect } from "react";


function AccountChoicePage() {
    useEffect(() => {
        window.scrollTo({
            top: document.documentElement.scrollHeight, behavior: 'smooth'});
        }, 
    []);
   
    return (
        <div>
        <div id="accountchoicepagecontainer">
            <AccountChoiceC/>
        </div>
        </div>
    );
}

export default AccountChoicePage;