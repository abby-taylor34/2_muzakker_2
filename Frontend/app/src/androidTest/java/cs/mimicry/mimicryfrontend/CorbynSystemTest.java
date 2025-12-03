package cs.mimicry.mimicryfrontend;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.support.test.internal.runner.junit4.AndroidJUnit4ClassRunner;

import androidx.test.espresso.intent.Intents;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.filters.LargeTest;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import cs.mimicry.mimicryfrontend.userInterface.LoginSignup.LoginActivity;
import cs.mimicry.mimicryfrontend.userInterface.LoginSignup.SignupActivity;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.Bestiary.BestiaryActivity;

@RunWith(AndroidJUnit4ClassRunner.class)
@LargeTest
public class CorbynSystemTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> scenarioRule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Before
    public void setup() { Intents.init(); }

    @After
    public void teardown() { Intents.release(); }

    @Test
    public void signupSuccessToLoginActivity() throws InterruptedException {

        onView(withId(R.id.login_signup_btn)).perform(click()); // navigate to signup

        // enter signup information
        onView(withId(R.id.signup_email_edt)).perform(
                typeText("x1@email.com"), closeSoftKeyboard()
        );
        onView(withId(R.id.signup_username_edt)).perform(
                typeText("x1"), closeSoftKeyboard()
        );
        onView(withId(R.id.signup_password_edt)).perform(
                typeText("123"), closeSoftKeyboard()
        );

        // signup the test user
        onView(withId(R.id.signup_signup_btn)).perform(click());

        // wait for network request to complete
        Thread.sleep(1000);

        // check if the this test is now in loginActivity, assuming a successful login
        intended(hasComponent(LoginActivity.class.getName()));
    }

    @Test
    public void signupFailure() throws InterruptedException {
        onView(withId(R.id.login_signup_btn)).perform(click()); // navigate to signup

        // enter signup information of an existing user in our database
        onView(withId(R.id.signup_email_edt)).perform(
                typeText("peter@gmail.com"), closeSoftKeyboard()
        );
        onView(withId(R.id.signup_username_edt)).perform(
                typeText("peter"), closeSoftKeyboard()
        );
        onView(withId(R.id.signup_password_edt)).perform(
                typeText("123"), closeSoftKeyboard()
        );

        // signup the exisiting user
        onView(withId(R.id.signup_signup_btn)).perform(click());

        // wait for network request to complete
        Thread.sleep(1000);

        // check if the test has remained in signupActivity, assuming a failed signup attempt.
        intended(hasComponent(SignupActivity.class.getName()));
    }

    @Test
    public void bestiaryInfoRetrievedSuccess() throws InterruptedException {
        // enter user peter's login information
        onView(withId(R.id.login_username_edt)).perform(
                typeText("peter"), closeSoftKeyboard()
        );
        onView(withId(R.id.login_password_edt)).perform(
                typeText("123"), closeSoftKeyboard()
        );

        // login with peter user
        onView(withId(R.id.login_login_btn)).perform(click());

        // allow time for network request
        Thread.sleep(1000);

        // test should now be in MainActivity now
        intended(hasComponent(MainActivity.class.getName()));

        // go to bestiary activity
        onView(withId(R.id.bestiary_button)).perform(click());

        // test should now be in bestiaryActivity now
        intended(hasComponent(BestiaryActivity.class.getName()));

        // wait for network GET request to complete
        Thread.sleep(1000);

        // flip the page to the stone golem
        onView(withId(R.id.flip_left)).perform(click());

        // check for beast name stone golem
        onView(withId(R.id.bestiary_book_beast_name))
                .check(matches(withText("Stone Golem")));
    }

    @Test
    public void profileInformationRetrievedSuccess() throws InterruptedException {
        // enter user peter's login information
        onView(withId(R.id.login_username_edt)).perform(
                typeText("peter"), closeSoftKeyboard()
        );
        onView(withId(R.id.login_password_edt)).perform(
                typeText("123"), closeSoftKeyboard()
        );

        // login with peter user
        onView(withId(R.id.login_login_btn)).perform(click());

        // allow time for network request
        Thread.sleep(1000);

        // test should now be in MainActivity now
        intended(hasComponent(MainActivity.class.getName()));

        // go to profile
        onView(withId(R.id.my_account_btn)).perform(click());

        Thread.sleep(1000);

        // check for correct UI display of peter's username
        onView(withId(R.id.profile_username_edt))
                .check(matches(withText("peter")));
    }
}
