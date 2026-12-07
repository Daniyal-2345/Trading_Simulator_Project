package com.mycompany.tradingsim;

import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
    RegistrationValidatorTest.class,
    UserSessionTest.class
})
public class TradeSimTestSuite {
}