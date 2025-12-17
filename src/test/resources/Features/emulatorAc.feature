# language: en
Feature: Manual Environment Control
@ortamOlustur
  Scenario: Set up and tear down the test environment without emulator reset
    Given the test environment is set up without reset
    Then the test environment is torn down
