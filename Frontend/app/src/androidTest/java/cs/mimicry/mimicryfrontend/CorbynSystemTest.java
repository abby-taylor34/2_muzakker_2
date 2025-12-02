package cs.mimicry.mimicryfrontend;

import android.support.test.internal.runner.junit4.AndroidJUnit4ClassRunner;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.filters.LargeTest;

import org.junit.Rule;
import org.junit.runner.RunWith;

import cs.mimicry.mimicryfrontend.userInterface.LoginSignup.LoginActivity;

@RunWith(AndroidJUnit4ClassRunner.class)
@LargeTest
public class CorbynSystemTest {

    private static final int SIMULATED_DELAY_MS = 500;

    @Rule
    public ActivityScenarioRule<LoginActivity> activityScenarioRule = new ActivityScenarioRule<>(LoginActivity.class);

}
