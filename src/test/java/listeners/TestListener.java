package listeners;

import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.Status;

import Reports.ExtentManager;
import Reports.ExtentTestmanager;
import utiles.ScreenshotUtil;

public class TestListener implements ITestListener {

    @Override
    public void onTestStart(ITestResult result) {
        ExtentTestmanager.setTest(
                ExtentManager.getInstance().createTest(result.getMethod().getMethodName())
        );
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        ExtentTestmanager.getTest().log(Status.PASS, "Test Passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {

        ExtentTestmanager.getTest().log(Status.FAIL,
                "Test Failed: " + result.getThrowable());

        String screenshotPath = ScreenshotUtil.captureScreenshot(result.getMethod().getMethodName());

        if (screenshotPath != null) {
            try {
                ExtentTestmanager.getTest().addScreenCaptureFromPath(screenshotPath);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onFinish(org.testng.ITestContext context) {
        ExtentManager.getInstance().flush();
    }
}