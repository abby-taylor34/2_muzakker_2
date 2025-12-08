package cs.mimicry.mimicryfrontend;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.intent.Intents.times;


import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;

import androidx.test.espresso.intent.Intents;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import cs.mimicry.mimicryfrontend.userInterface.Lobbies.CreateLobbyActivity;
import cs.mimicry.mimicryfrontend.userInterface.Lobbies.WaitingRoom.LobbyWaitingRoomActivity;
import cs.mimicry.mimicryfrontend.userInterface.LoginSignup.LoginActivity;
import cs.mimicry.mimicryfrontend.userInterface.MainActivity;

@RunWith(AndroidJUnit4.class)
@LargeTest
public class ColeSystemTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> scenarioRule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Before
    public void setup() { Intents.init(); }

    @After
    public void teardown() { Intents.release(); }

    @Test
    public void loginSuccess() throws InterruptedException{
        onView(withId(R.id.login_username_edt)).perform(
                typeText("cflick55"), closeSoftKeyboard()
        );

        onView(withId(R.id.login_password_edt)).perform(
                typeText("123"), closeSoftKeyboard()
        );

        onView(withId(R.id.login_login_btn)).perform(click());

        //Wait for server response and navigation
        Thread.sleep(2000);

        //Check that MainActivity was launched (success case)
        intended(hasComponent(MainActivity.class.getName()));
    }

    @Test
    public void loginFailure() throws InterruptedException{
        onView(withId(R.id.login_username_edt)).perform(
                typeText("IDontExist"), closeSoftKeyboard()
        );

        onView(withId(R.id.login_password_edt)).perform(
                typeText("notAPassword"), closeSoftKeyboard()
        );

        onView(withId(R.id.login_login_btn)).perform(click());

        Thread.sleep(2000);

        //We do two checks because there is no log of the error only putting it into the test text

        //First Check:No navigation happened
        intended(hasComponent(MainActivity.class.getName()), times(0));

        //Second Check: Verify we're still on login page
        onView(withId(R.id.login_login_btn)).check(matches(isDisplayed()));
    }

    @Test
    public void createPublicLobbySuccess() throws InterruptedException{
        //Login
        onView(withId(R.id.login_username_edt)).perform(
                typeText("cflick55"), closeSoftKeyboard()
        );

        onView(withId(R.id.login_password_edt)).perform(
                typeText("123"), closeSoftKeyboard()
        );

        onView(withId(R.id.login_login_btn)).perform(click());

        Thread.sleep(2000);

        //Navigate to CreateLobbyActivity
        onView(withId(R.id.create_lobby_button)).perform(click());

        Thread.sleep(1000);

        onView(withId(R.id.create_public_button)).perform(click());

        //Wait for lobby creation and WebSocket connection
        Thread.sleep(2000);

        //Verify we navigated to LobbyWaitingRoomActivity
        intended(hasComponent(LobbyWaitingRoomActivity.class.getName()));
    }

    @Test
    public void createPrivateLobbySuccess() throws InterruptedException{
        //Login
        onView(withId(R.id.login_username_edt)).perform(
                typeText("cflick55"), closeSoftKeyboard()
        );
        onView(withId(R.id.login_password_edt)).perform(
                typeText("123"), closeSoftKeyboard()
        );
        onView(withId(R.id.login_login_btn)).perform(click());
        Thread.sleep(2000);

        //Navigate to CreateLobbyActivity
        onView(withId(R.id.create_lobby_button)).perform(click());
        Thread.sleep(1000);

        //Delete any existing lobby because that's relevant
        onView(withId(R.id.create_lobby_delete_button)).perform(click());
        Thread.sleep(2000);

        //Create private lobby
        onView(withId(R.id.create_private_button)).perform(click());
        Thread.sleep(7000);

        //Verify navigation, MUST use times(1) because of intent being weird
        intended(hasComponent(LobbyWaitingRoomActivity.class.getName()), times(1));
    }
}
