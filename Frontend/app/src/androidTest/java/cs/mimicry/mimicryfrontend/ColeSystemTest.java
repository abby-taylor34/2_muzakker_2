package cs.mimicry.mimicryfrontend;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import org.junit.Test;

import cs.mimicry.mimicryfrontend.userInterface.LoginSignup.LoginActivity;

public class ColeSystemTest {

    @Test
    public void loginSuccess() throws InterruptedException{
        //Inputs the basic info into the login user username
        onView(withId(R.id.login_username_edt)).perform(
                typeText("cflick55"), closeSoftKeyboard()
        );

        //Inputs the basic info into the login user password
        onView(withId(R.id.login_password_edt)).perform(
                typeText("123"), closeSoftKeyboard()
        );

        //Tries to login but is unable
        onView(withId(R.id.login_login_btn)).perform(click());

        //Waits for a second for the server
        Thread.sleep(1000);

        //Checks, will be true(hopefully)
        intended(hasComponent(LoginActivity.class.getName()));
    }

    @Test
    public void loginFailure() throws InterruptedException{

        //Inputs the basic info into the login user username
        onView(withId(R.id.login_username_edt)).perform(
                typeText("IDontExist"), closeSoftKeyboard()
        );

        //Inputs the basic info into the login user password
        onView(withId(R.id.login_password_edt)).perform(
                typeText("notAPassword"), closeSoftKeyboard()
        );

        //Tries to login but is unable
        onView(withId(R.id.login_login_btn)).perform(click());

        //Waits for a second for the server
        Thread.sleep(1000);

        //Checks, will be false(hopefully)
        intended(hasComponent(LoginActivity.class.getName()));
    }



}
