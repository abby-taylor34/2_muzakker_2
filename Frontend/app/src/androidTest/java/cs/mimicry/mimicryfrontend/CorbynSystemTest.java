package cs.mimicry.mimicryfrontend;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.longClick;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withTagValue;
import static androidx.test.espresso.matcher.ViewMatchers.withText;


import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.core.AllOf.allOf;

import androidx.test.espresso.contrib.RecyclerViewActions;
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
import cs.mimicry.mimicryfrontend.userInterface.UserProfile.Profile.ProfileActivity;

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

    /**
     * This tests changing profile picture in ProfileActivity.
     * @throws InterruptedException
     */
    @Test
    public void profilePfpChange() throws InterruptedException {
        // log in with user perry
        onView(withId(R.id.login_username_edt)).perform(
                typeText("perry"), closeSoftKeyboard()
        );
        onView(withId(R.id.login_password_edt)).perform(
                typeText("123"), closeSoftKeyboard()
        );

        // navigate to profile page
        onView(withId(R.id.login_login_btn)).perform(click());
        Thread.sleep(1000);
        onView(withId(R.id.my_account_btn)).perform(click());
        Thread.sleep(1000);

        // click to display profile picture change selection
        onView(withId(R.id.profile_change_pfp)).perform(click());
        onView(withId(R.id.profiles_pfp_grid))
                .inRoot(isDialog())
                .check(matches(isDisplayed()));

        // click on pfp2, sends request to change
        onView(allOf(
                withTagValue(is("pfp_2")),
                isDescendantOfA(withId(R.id.profiles_pfp_grid))
        )).perform(click());

        // check that the UI updated as pfp2
        Thread.sleep(1000);
        onView(withId(R.id.profile_pfp))
                .check(matches(withTagValue(is("pfp_2"))));

        // navigate to main screen and log out user
        onView(withId(R.id.profile_back_btn)).perform(click());
        onView(withId(R.id.logout_button)).perform(click());
        onView(withText("Logout")).perform(click());

        // log in again with user perry
        onView(withId(R.id.login_username_edt)).perform(
                typeText("perry"), closeSoftKeyboard()
        );
        onView(withId(R.id.login_password_edt)).perform(
                typeText("123"), closeSoftKeyboard()
        );

        // navigate to profile again
        onView(withId(R.id.login_login_btn)).perform(click());
        Thread.sleep(1000);
        onView(withId(R.id.my_account_btn)).perform(click());
        Thread.sleep(1000);

        // check for pfp_2 being displayed
        onView(withId(R.id.profile_pfp))
                .check(matches(withTagValue(is("pfp_2"))));

        // reset profile picture back to default and close test
        onView(withId(R.id.profile_change_pfp)).perform(click());
        onView(withId(R.id.profiles_pfp_grid))
                .inRoot(isDialog())
                .check(matches(isDisplayed()));

        onView(allOf(
                withTagValue(is("pfp_default")),
                isDescendantOfA(withId(R.id.profiles_pfp_grid))
        )).perform(click());
    }

    /**
     * This tests the friendship system UI. Tests friend request sending and accepting
     * between two users "georgie" and "callie". Also tests removing friend to end the test,
     * along with accepting friend requests within the notifications page.
     * @throws InterruptedException
     */
    @Test
    public void profileSendFriendRequestFlow() throws InterruptedException {
        // log in with user georgie
        onView(withId(R.id.login_username_edt)).perform(
                typeText("georgie"), closeSoftKeyboard()
        );
        onView(withId(R.id.login_password_edt)).perform(
                typeText("123"), closeSoftKeyboard()
        );

        // navigate to profile page
        onView(withId(R.id.login_login_btn)).perform(click());
        Thread.sleep(1000);
        onView(withId(R.id.my_account_btn)).perform(click());
        Thread.sleep(1000);

        // ensure that the user georgie is loaded in UI
        onView(withId(R.id.profile_username_edt))
                .check(matches(withText("georgie")));

        // search for user callie
        onView(withId(R.id.profile_search_bar)).perform(
                typeText("callie"), closeSoftKeyboard()
        );

        onView(withId(R.id.profile_search_btn)).perform(click());
        Thread.sleep(1000);

        // ensure that callie is loaded into the profile UI
        onView(withId(R.id.profile_username_edt))
                .check(matches(withText("callie")));

        // click add friend and confirm friend request send
        onView(withId(R.id.profile_add_friend_btn)).perform(click());
        onView(withText("Send friend request")).perform(click());
        Thread.sleep(1000);

        // log out user georgie
        onView(withId(R.id.profile_back_btn)).perform(click());
        Thread.sleep(1000);
        onView(withId(R.id.profile_back_btn)).perform(click());
        onView(withId(R.id.logout_button)).perform(click());
        onView(withText("Logout")).perform(click());

        // log in again with user callie
        onView(withId(R.id.login_username_edt)).perform(
                typeText("callie"), closeSoftKeyboard()
        );
        onView(withId(R.id.login_password_edt)).perform(
                typeText("123"), closeSoftKeyboard()
        );

        // navigate to profile page
        onView(withId(R.id.login_login_btn)).perform(click());
        Thread.sleep(1000);
        onView(withId(R.id.my_account_btn)).perform(click());
        Thread.sleep(1000);

        // ensure that callie is loaded into the UI
        onView(withId(R.id.profile_username_edt))
                .check(matches(withText("callie")));

        onView(withId(R.id.profile_notifications_btn)).perform(click());
        Thread.sleep(1000);

        // click on georgie's friend request and accept it
        onView(withId(R.id.notifications_recycler_view))
                .perform(RecyclerViewActions.actionOnItem(
                        hasDescendant(withText("georgie sent a friend request! Would you like to accept?")),
                        click()
                ));

        // accept georgie's friend request
        onView(withText("Accept")).perform(click());
        Thread.sleep(1000);

        // clear all notifications and log out back to georgie
        onView(withId(R.id.notifications_clear_btn)).perform(click());
        Thread.sleep(1000);
        onView(withId(R.id.notifications_back_btn)).perform(click());
        Thread.sleep(1000);
        onView(withId(R.id.profile_back_btn)).perform(click());
        onView(withId(R.id.logout_button)).perform(click());
        onView(withText("Logout")).perform(click());

        // log into georgie
        onView(withId(R.id.login_username_edt)).perform(
                typeText("georgie"), closeSoftKeyboard()
        );
        onView(withId(R.id.login_password_edt)).perform(
                typeText("123"), closeSoftKeyboard()
        );
        onView(withId(R.id.login_login_btn)).perform(click());
        onView(withId(R.id.my_account_btn)).perform(click());
        Thread.sleep(1000);
        onView(withId(R.id.profile_notifications_btn)).perform(click());
        Thread.sleep(1000);

        // check for friend request accept from callie
        onView(withId(R.id.notifications_recycler_view))
                .check(matches(hasDescendant(withText("callie accepted your friend request!"))));

        // now clear single notification accept message
        onView(withId(R.id.notifications_recycler_view))
                .perform(RecyclerViewActions.actionOnItem(
                        hasDescendant(withText("callie accepted your friend request!")),
                        longClick()
                ));
        onView(withText("Delete")).perform(click());

        onView(withId(R.id.notifications_back_btn)).perform(click());

        Thread.sleep(1000);
        // check for callie in georgie's friendslist
        onView(withId(R.id.profile_friends_recyclerview))
                .check(matches(hasDescendant(withText("callie"))));

        onView(withId(R.id.profile_friends_recyclerview))
                .perform(RecyclerViewActions.actionOnItem(
                        hasDescendant(withText("callie")),
                        click()
                ));

        // now unfriend callie to reset the test
        onView(withId(R.id.profile_remove_friend_btn)).perform(click());
        onView(withText("Confirm remove friend")).perform(click());
    }
}
