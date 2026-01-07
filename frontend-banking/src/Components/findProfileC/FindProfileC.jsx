import axios from "axios";
import { useState } from "react";
import { useForm} from "react-hook-form";
import { Link } from "react-router-dom";


function FindProfileC() {
    //handlesubmit = onclick send  response as FindprofileDTO object the api request to get the id. if id is returned, render a success message and render a button to go to registration page and send the profile id.
    //if id is not returned render p element with error message.

    const {register, handleSubmit, formState: {errors, isValid, isSubmitting} } =useForm();
    const [errorMessage, setErrorMessage] = useState('');
    const [showSuccess, setShowSuccess] = useState(false);
    const [profileExists, setProfileExists] = useState(false);
    const [errorResponse, setErrorResponse] = useState(false);


    const onSubmit = async(data) => {
        setErrorMessage('');
        setShowSuccess(false);
        setProfileExists(false);
    

    try {
        const response = await axios.post('http://localhost:8080/ironbank/onlinebanking/findprofile', data);
        const profileId = response.data.profileId;
        localStorage.setItem('profileId', profileId);
        setShowSuccess(true);

    } catch (error) {
            console.error('Full error object:', error);
            console.error('Error response:', error.response); 

            if (error.response) {
                const status = error.response.status;
                const message = error.response.data?.message || error.response.data || 'An error occurred';

                if (status === 404) {
                    setErrorMessage(message);
                    setShowSuccess(false);
                    setProfileExists(false);
                    setErrorResponse(true);
                } else if (status === 409) {
                    setErrorMessage(message);
                    setProfileExists(true);
                    setShowSuccess(false);
                } else {
                    setErrorMessage('An unexpected error occurred');
                    setShowSuccess(false);
                    setProfileExists(false);
                }
            } else {
                setErrorMessage('Network error. Please try again.');
                console.error('Network error:', error.message);
            }
        }
};

    return(
        <div className="find-profile-container">
            {showSuccess && (
                <div>
                    <p>Profile found!</p>
                    <p>Click 'next' to continue creating your online banking account</p>
                    <Link to="/olbprofilecreation" state={{fromFindProfile:true}}>
                        <button type="button">Next</button>
                    </Link>
                </div>
            )}
            {errorResponse && (
                <div>
                    <p>{errorMessage}</p>
                    <Link to="/">
                        <button>Go to home page.</button>
                    </Link>
                </div>
            )}
            {profileExists && (
                <div>
                    <p>{errorMessage}</p>
                    <Link to="/accountlogin">
                        <button>Log In</button>
                    </Link>
                </div>
            )}
            <h2>Find profile</h2>
            <br></br>
            <br/>
            <h4>Fill out the information below to find your profile.</h4>
            <h4>This information is needed to connect your online profile to your acounts.</h4>

            <form onSubmit={handleSubmit(onSubmit)} noValidate>
                <div className="find-profile-inputs">
                <label>
                    Account Number:
                    <input type="text" placeholder="Enter your bank account # " name="accountNumber"{...register("accountNumber", {required: "Account number is required", minLength: {value: 9, message: "Account number should be 9 digits."}})}></input>
                    <p>{errors.accountNumber?.message}</p>
                </label>
                </div>

                <div className="find-profile-inputs">
                <label>
                    Phone:
                    <input type="text" placeholder="Enter your phone number" name="phone" {...register("phone", {required: "phone number is required", pattern: { value: /^[0-9]{10}$/, message: "Please enter a valid 10-digit phone number."}})}></input>
                    <p>{errors.phone?.message}</p>
                </label>
                </div>

                <div className="find-profile-inputs">
                <label>
                    Email:
                    <input type="email" placeholder="Enter your email address" name="email"{...register("email", { required: "Email is required"})}></input>
                    <p>{errors.email?.message}</p>
                </label>
                </div>
                <button type="submit" disabled={!isValid || isSubmitting}>
                    {isSubmitting ? 'Searching...' : 'Find Profile'}
                </button>
            </form>
        </div>
    )
}

export default FindProfileC