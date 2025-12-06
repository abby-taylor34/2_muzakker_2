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



import androidx.test.espresso.intent.Intents;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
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

@RunWith(AndroidJUnit4.class)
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
    public void signupFailureEmptyFields() throws InterruptedException {

        onView(withId(R.id.login_signup_btn)).perform(click()); // navigate to signup

        // enter signup information (only username and password, email empty)
        onView(withId(R.id.signup_username_edt)).perform(
                typeText("x4"), closeSoftKeyboard()
        );
        onView(withId(R.id.signup_password_edt)).perform(
                typeText("123"), closeSoftKeyboard()
        );

        // signup the test user
        onView(withId(R.id.signup_signup_btn)).perform(click());

        // wait for network request to complete
        Thread.sleep(1000);

        // Test should remain in signupActivity, as email field was left empty
        intended(hasComponent(SignupActivity.class.getName()));
    }

    @Test
    public void signupFailureUserExists() throws InterruptedException {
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
        Thread.sleep(2000);

        // flip the page to the stone golem
        onView(withId(R.id.flip_right)).perform(click());

        // Add test for clearing bestiary info

        // check for beast name stone golem
        onView(withId(R.id.bestiary_book_beast_name))
                .check(matches(withText("Name: Stonehedge Golem")));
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

    public void profileFriendRequest() {
        // this test will cover friend requesting system, with exception of
        // rejecting friend requests.
        // Also tests profile search bar and friends list, and friend removal
        // Also tests notification system with clear all notifications.

        // this test will log a user, take user to profile,
        // search a user's name, and send a friend request.
        // the test will then log out of the current user, and change to the
        // receiver user's account to access notifications,
        // where the test will accept the friend request.
        // CHECK IF THESE USERS ARE FRIENDS AFTER ACCEPTING.
        // take user back to profile, and check if the user exists in their friendslist.
        // logout and login into sender user, and go to notifications to check if they received
        // friend accept received notification
        // click clear all notifications
        // then unfriend the friends so the test can be ran again
    }
}
