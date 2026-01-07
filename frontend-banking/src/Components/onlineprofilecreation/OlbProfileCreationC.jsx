import { useForm } from "react-hook-form";  
import axios from "axios";
import { useState } from "react";
import { Link } from "react-router-dom";
import { useLocation } from "react-router-dom";
import { useEffect } from "react";



function OlbProfileCreationC() {

    const form = useForm({mode: 'onBlur'});
    const {register, formState, handleSubmit, getValues} = form;
    const {errors, isValid, isSubmitting} = formState;
    const location = useLocation();
    const [showAccChoice, setShowAccChoice] = useState(false);
    const [submitError, setSubmitError] = useState('');
    const [username, setUsername] = useState('');
    const [showLogin, setShowLogin] =useState(false);
    const validNavigation = location.state?.fromFindProfile || location.state?.fromAccForm;
    const [generalError, setGeneralError]= useState(!validNavigation);
    const generalErrorMessage = "Please find account first";




    useEffect(() => {
        if (!validNavigation) {
            localStorage.removeItem("profileId");

        }
    }, [validNavigation]);
    
    const onSubmit = async (olbprofileform) => {
        if (generalError) return;
        const profileId = localStorage.getItem('profileId');
        console.log("profileId from storage:", profileId, typeof profileId)
        if(!profileId || profileId === "null") {
            setSubmitError("Try Again Later");
            setGeneralError(true);
            window.scrollTo({ top: 0, behavior: 'smooth' });
            return;
        }

        const accountinfo = {
            username: olbprofileform.username,
            password: olbprofileform.password,
            profileId: profileId
        }

        try{
        const response = await axios.post('http://localhost:8080/ironbank/onlinebankingprofile/create', accountinfo)
            console.log(response);
            setUsername(olbprofileform.username);
            if (location.state?.fromAccForm) {
                setShowAccChoice(true);
                setShowLogin(false);
            } else if(location.state?.fromFindProfile) {
                setShowLogin(true);
            }
        } catch(error) {
            if(error.response){
            setSubmitError(error.response.data);
            }
        }
    } 

    return (
        <div className="login-container">
            {submitError && (
                    <div className="error-message">
                        <p>{submitError}</p>
                    </div>
                )}
                {generalError && (
                    <div className="error-message">
                        <p>{generalErrorMessage}</p>
                    </div>
                )}
                {showAccChoice && (
                <div className="success-message">
                    <p>Online Account Created Successfully!</p><br/>
                    <p>Click 'Next' to set up your bank account</p>
                    <Link to="/accountchoice" state={{username: username}}>
                    <button>Next</button>
                    </Link>
                </div>
                )}
                { showLogin && (
                    <div>
                        <p>Your online banking profile has been created.</p>
                        <p>Login to use your account</p>
                        <Link to="/accountlogin" state={{username: username, fromOlbProfileCreation: true}}>
                            <button>Login</button>
                        </Link>
                    </div>
                )}
            <form className="onlineprofilecreationform" onSubmit={handleSubmit(onSubmit)} noValidate> 
                <h1>Online Profile Creation</h1>
                <label>
                    Username:
                    <input type="text" name="username" id="username" {...register("username", {required:"Username is required"})}/>
                    <p>{errors.username?.message}</p>
                </label>

                <label>
                    Password:
                    <input type="password" name="password" id="password" {...register("password", {required: "Password is required"})} />
                    <p>{errors.password?.message}</p>
                </label>

                <label>
                    Confirm Password:
                    <input type="password" name="confirmPassword" id="passwordconf" 
                    {...register("confirmPassword", 
                    { required: "Please confirm passowrd",
                    validate: (value) => {
                    const password = getValues("password");
                    return value === password || "Passwords didn't match"
                    } })}/>
                    <p>{errors.confirmPassword?.message}</p>
                </label>
                <button type="submit" disabled={!isValid || isSubmitting}>Create Profile</button>
            </form>
        </div>
    );
    }
    
export default OlbProfileCreationC;