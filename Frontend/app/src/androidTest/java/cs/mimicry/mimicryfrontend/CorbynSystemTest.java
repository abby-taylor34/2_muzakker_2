package cs.mimicry.mimicryfrontend;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import static org.hamcrest.CoreMatchers.allOf;

import android.support.test.internal.runner.junit4.AndroidJUnit4ClassRunner;

import androidx.test.espresso.intent.Intents;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.filters.LargeTest;

import com.android.volley.Request;
import com.android.volley.RequestQueue;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;

import cs.mimicry.mimicryfrontend.userInterface.LoginSignup.LoginActivity;
import cs.mimicry.mimicryfrontend.userInterface.LoginSignup.SignupActivity;
import cs.mimicry.mimicryfrontend.userInterface.VolleySingleton;

@RunWith(AndroidJUnit4ClassRunner.class)
@LargeTest
public class CorbynSystemTest {

    private RequestQueue mockQueue;

    @Rule
    public ActivityScenarioRule<LoginActivity> activityScenarioRule = new ActivityScenarioRule<>(LoginActivity.class);

    @Before
    public void setup() {
        mockQueue = Mockito.mock(RequestQueue.class);
        VolleySingleton mockSingleton = Mockito.mock(VolleySingleton.class);
        Mockito.when(mockSingleton.getRequestQueue()).thenReturn(mockQueue);
        Mockito.doAnswer(invocation -> {
            Request request = invocation.getArgument(0);
            return null;
        }).when(mockSingleton).addToRequestQueue(Mockito.any());
        VolleySingleton.setMockInstance(mockSingleton);
    }

    @Test
    public void testSignup() {
        Intents.init();
        onView(withId(R.id.login_signup_btn)).perform(click());

        // ensure that test has moved from LoginActivity to SignupActivity
        intended(allOf(
                hasComponent(SignupActivity.class.getName())
        ));



    }
}
