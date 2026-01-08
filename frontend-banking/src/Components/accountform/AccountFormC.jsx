import { useForm } from 'react-hook-form'
import {DevTool} from '@hookform/devtools'
import { useState } from 'react'
import axios from 'axios';
import { Link } from 'react-router-dom';


/* 
A form component for users that have no accounts or profiles with the bank. 
The form is seperated into two parts. The first part is to gather personal information and
the second part is to gather drivers license information to verify identity.
If submitted successfully and backend return ok status, a row is created for the client in the 
IronBankProfile table which allows them to create online banking accounts and 
open checking or savings accounts.
*/

function AccountFormC() {

    const form = useForm();
    const {register, control, handleSubmit, formState, trigger} = form;

    const {errors,isValid, isSubmitting} = formState;
    const [showSuccess, setShowSuccess] = useState(false);
    const [submitError, setSubmitError] = useState('');
    const [hasSubmitted, setHasSubmitted] = useState(false);
    const [fieldError, setFieldError] = useState(false);
    const [existsError, setExistsError] = useState(false);
    const [otherErr, setOtherErr] = useState(false);

    const onSubmit = async (formdata) => {
        setHasSubmitted(true);
        const accform = {
            ...formdata,
            signed: formdata.signed && formdata.signed.length > 0
        };
        try{
            const response = await axios.post('http://localhost:8080/ironbank/submitform', accform)
            const profileId = response.data.profileId;
            localStorage.setItem('profileId', profileId);
            setShowSuccess(true);
            window.scrollTo({top: 0, behavior: 'smooth'});
        } catch (error) {
            if(error.response){
            const status = error.response.status;
            setSubmitError(error.response.data?.message);
                if(status==422) {
                    setFieldError(true);
                    window.scrollTo({top: 0, behavior: 'smooth'});
                } else if(status==406) {
                    setExistsError(true);
                    window.scrollTo({top: 0, behavior: 'smooth'});
                } else {
                    setOtherErr(true);
                    window.scrollTo({top: 0, behavior: 'smooth'});
                }   
            }
        }
        
    }



    const [step, setStep] =useState(1);


    const handleNext = async () => {
        const validatestep = await trigger (["fName", "lName", "birthDate", "phone", "email"]);
        if(validatestep) {
            setStep(2);
        }
    }





    return(
        <div>
            <div>
                {showSuccess && (
                <div className="success-message">
                    <p>Form submitted successfully!</p>
                    <p>Click 'Next' to continue creating your online profile!</p>
                    <Link to="/olbprofilecreation" state={{fromAccForm:true}}><button type="button">Next</button></Link>
                </div>
                )}
                {existsError && (
                    <div className="error-message">
                        <p>{submitError}</p>
                    </div>
                )}
                {fieldError && (
                    <div className="error-message">
                        <p>{submitError}</p>
                    </div>
                )}
                {otherErr && (
                    <div className="error-message">
                        <p>{submitError}</p>
                    </div>
                )}                
            </div>
        <form id="applicationform" onSubmit={handleSubmit(onSubmit)} noValidate>
            <h2 className= "app-form-title">Account Application Form</h2>
            {step === 1 && (
            <div className='form-content'>
            <label>
                First Name:
            <input type="text" placeholder="Type your first name" id="fName" {...register("fName",  {required: "First name is required"})}/>
            <p>{errors.fName?.message}</p>
            </label>

            <label>
                Last Name:
                <input type = "text" placeholder="Type your last name" id="lName" {...register("lName", {required: "Last name is required"})}/>
                <p>{errors.lName?.message}</p>
            </label>

            <label>
                Birth Date:
                <input type = "date" placeholder="What's your birth date" id="birthDate" {...register("birthDate", {required: "DOB is required"})}/>
                <p>{errors.birthDate?.message}</p>
            </label>

            <label>
                Phone Number:
                <input type ="tel" placeholder="What's your phone number"id="phone" {...register("phone", {required: "Phone Number is required"})}/>
                <p>{errors.phone?.message}</p>
            </label>

            <label>
                Email Address:
                <input type = "email" placeholder="example@example.com" id="email" {...register("email", {required: "Email Address is required"})}/>
                <p>{errors.email?.message}</p>
            </label>
            <div className='form-content-button'>
            <button type="button" onClick={handleNext}>Next</button>
            </div>
            </div>
            )}



            {step ===2 && (
            <div>
            <label>
                Drivers License Number:
                <input type = "text" placeholder="Driver License Number" maxLength={9} id="dLicense" {...register("dLicense", {required: "This field is required"})}/>
                <p>{errors.dLicense?.message}</p>
            </label>

            <label>
                Drivers License First Name:
                <input type = "text" placeholder="First name on drivers license" id="dlFname" {...register("dlFname", {required: "This field is required"})}/>
                <p>{errors.dlFname?.message}</p>
            </label>

            <label>
                Drivers License Last Name:
                <input type = "text" placeholder="Last ame on river license" id="dlLname" {...register("dlLname", {required: "This field is required"})}/>
                <p>{errors.dlLname?.message}</p>
            </label>

            <label>
                DOB on Driver License:
                <input type = "date" placeholder="DOB on Drivers License" id="dlDob" {...register("dlDob", {required: "This field is required"})} />
                <p>{errors.dlDob?.message}</p>
            </label>

            <label>
                DL Expiration Date:
                <input type = "date" placeholder="DL Expiration Date" id="dlExpirationDate" {...register("dlExpirationDate", {required: "This field is required"})}/>
                <p>{errors.dlExpirationDate?.message}</p>
            </label>
            <div>

            </div>

            <label>
                Signature:
                <input type = "Text" placeholder="Type your name to sign" id="signed" {...register("signed", {required: "This field is required"})}/>
                <p>{errors.signed?.message}</p>
            </label>
            <div className="acc-form-two-buttons">
                <button className="form-submit-btn"type="submit" disabled={!isValid || isSubmitting || hasSubmitted}>Submit &#x2714;</button>
                <button type="button" onClick={() => setStep(1)}>Back</button>
            </div>
            </div>
            )}
        </form>
        <DevTool control={control} />
        </div>
    )
}

export default AccountFormC