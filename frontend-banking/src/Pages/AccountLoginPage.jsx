import AccountLoginC from "../Components/accountlogin/AccountLoginC";


function AccountLoginPage({setLoggedIn}) {
    return (
        <div className="accountloginpagecontainer">
            <AccountLoginC setLoggedIn={setLoggedIn}/>
        </div>
    );
}

export default AccountLoginPage;