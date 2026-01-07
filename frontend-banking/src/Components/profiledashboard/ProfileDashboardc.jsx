import { useState } from "react";
import api from "../../api/AxiosConfig";
import { useEffect } from "react";


function ProfileDashboardC() {

    const [changePhone, setChangePhone] = useState(false);
    const [changeEmail, setChangeEmail] = useState(false);
    const [profile, setProfile] = useState();
    const [error,setError]= useState('');
    const [loading, setLoading] = useState(false);
    const [newPhone, setNewPhone] = useState('');
    const [newEmail, setNewEmail] = useState('');

    const myFunc = () =>{
        if(!changeEmail) {
        setChangeEmail(true);
        } else {
            setChangeEmail(false);
        }
    }

    const myFuncTwo = () => {
        if(!changePhone) {
        setChangePhone(true);
        } else {
            setChangePhone(false);
        }
    }

    useEffect(() => {
    fetchProfile();
}, []);

    const onSubmitPhone = async (e) => {
        e.preventDefault();
        try {
            const olBankingId = localStorage.getItem('olBankingId');
            const response = await api.patch(`/ironbank/profilepage/updatephone/${olBankingId}`, {phone: newPhone});
            console.log('Phone Updated', response.data);
            setProfile({...profile, phone: newPhone});
            setChangePhone(false);
        } catch(error) {
            console.error("error updating phone", error.message);
        }
    } 

    const onSubmitEmail = async (e) => {
        e.preventDefault();
        try {
            const olBankingId = localStorage.getItem('olBankingId');
            const response = await api.patch(`/ironbank/profilepage/updateemail/${olBankingId}`, {email: newEmail});
            console.log('Phone Updated', response.data);
            setProfile({...profile, email: newEmail});
            setChangePhone(false);
        } catch(error) {
            console.error("error updating phone", error.message);
        }
    }

const fetchProfile = async () => {
    try{
        setLoading(true);
        const response = await api.get("/ironbank/profilepage/viewprofile");
        setError('');
        setProfile(response.data);
    } catch(err) {
        console.error('Error fetching accounts:', err);
        setError('Could not to load.')
    } finally {
        setLoading(false);
    }
};
 
    return (
        <div className="profile-details">
            <h2>Profile Details</h2>
            {loading ? (
                <p>Loading...</p>
            ) : error ? ( <p style={{color: 'red'}}>{error}</p>) 
            : profile ?
            (
            <>
            <p>First name: {profile.fName}</p>
            <p>Last name: {profile.lName}</p>
            <p>Birthdate: {profile.birthDate}</p>
            <div className="updateable">
                <p>Phone: {profile.phone}</p>
                <span><button onClick={myFuncTwo}>Update Phone</button></span> 
                {changePhone && (<form onSubmit={onSubmitPhone}><input type="text" placeholder="Enter new phone number" 
                                                value={newPhone}
                                                onChange={(e) => setNewPhone(e.target.value)} required >
                                                </input><button type="submit">Save</button></form>)}
            </div>
            <div className="updateable">
                <p>Email: {profile.email}</p>
                <span><button onClick={myFunc}>Update Email</button></span>
                {changeEmail && (<form onSubmit={onSubmitEmail}><input type="text" placeholder="Enter new email"
                                                value={newEmail}
                                                onChange={(e) => setNewEmail(e.target.value)} required >
                                                </input><button type="submit">Save</button></form>)}
            </div>
            </>
            ) : (<p>No profile data available</p>)}
        </div>
    )
}

export default ProfileDashboardC