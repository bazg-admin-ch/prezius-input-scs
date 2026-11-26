'use strict';
globalThis.ngJest = {
  skipNgcc: true
};
module.exports = {
  preset: 'jest-preset-angular',
  setupFilesAfterFramework: ['<rootDir>/tests/setup-jest.ts'],
  setupFilesAfterEnv: ['<rootDir>/tests/setup-jest.ts'],
  coverageDirectory: '<rootDir>/coverage/sonarQube',
  collectCoverageFrom: ['<rootDir>/src/**/*.ts'],
  testResultsProcessor: 'jest-sonar-reporter',
  globalSetup: '<rootDir>/tests/global-setup-jest.js',
  roots: ['src'],
  prettierPath: null,
  collectCoverage: true,
  coveragePathIgnorePatterns: ['/node_modules/', '/tests/']
};
