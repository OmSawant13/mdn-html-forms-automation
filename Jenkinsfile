// Jenkins pipeline for Topic 60: MDN HTML Forms test automation
//
// What the Jenkins machine needs: JDK 17+, Maven, Google Chrome, Node.js 18+, Apache JMeter (on PATH)
// Jenkins plugins: Pipeline, Git, JUnit, HTML Publisher
//
// Stages: Checkout -> Build -> Selenium (POM + Extent) -> Cypress -> JMeter -> Publish reports

pipeline {
    agent any

    parameters {
        choice(name: 'SELENIUM_SUITE', choices: ['all', 'critical'],
               description: 'all = 18 Selenium tests, critical = the 6 critical scenarios')
        booleanParam(name: 'RUN_CYPRESS', defaultValue: true, description: 'Run the Cypress scenario')
        booleanParam(name: 'RUN_JMETER', defaultValue: true, description: 'Run the 3 JMeter load tests')
    }

    options {
        timestamps()
        timeout(time: 45, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'mvn -B clean test-compile'
            }
        }

        stage('Selenium Tests (POM)') {
            steps {
                script {
                    def groups = params.SELENIUM_SUITE == 'critical' ? '-Dgroups=critical' : ''
                    // ignoreFailures=true: keep going so reports are always published;
                    // the junit step below marks the build UNSTABLE if any test failed.
                    sh "mvn -B test -Dheadless=true -DignoreFailures=true ${groups}"
                }
            }
        }

        stage('Cypress Test') {
            when { expression { params.RUN_CYPRESS } }
            steps {
                dir('cypress-tests') {
                    sh 'npm ci || npm install'
                    // Errors are caught so the JMeter stage and reports still run
                    catchError(buildResult: 'UNSTABLE', stageResult: 'FAILURE') {
                        sh 'npx cypress run --browser chrome --reporter junit --reporter-options "mochaFile=results/cypress-[hash].xml"'
                    }
                }
            }
        }

        stage('JMeter Load Tests') {
            when { expression { params.RUN_JMETER } }
            steps {
                sh './jmeter/run-all.sh'
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true,
                  testResults: 'target/surefire-reports/*.xml, cypress-tests/results/*.xml'

            publishHTML(target: [
                reportName: 'Extent Report (Selenium)',
                reportDir: 'reports',
                reportFiles: 'ExtentReport.html',
                keepAll: true, alwaysLinkToLastBuild: true, allowMissing: true
            ])
            publishHTML(target: [
                reportName: 'JMeter LT-01 Hub Load',
                reportDir: 'jmeter/results/LT01_Forms_Hub_Load_dashboard',
                reportFiles: 'index.html',
                keepAll: true, alwaysLinkToLastBuild: true, allowMissing: true
            ])
            publishHTML(target: [
                reportName: 'JMeter LT-02 Tutorials Journey',
                reportDir: 'jmeter/results/LT02_Form_Tutorials_Journey_dashboard',
                reportFiles: 'index.html',
                keepAll: true, alwaysLinkToLastBuild: true, allowMissing: true
            ])
            publishHTML(target: [
                reportName: 'JMeter LT-03 Spike API',
                reportDir: 'jmeter/results/LT03_Spike_Search_And_JSON_API_dashboard',
                reportFiles: 'index.html',
                keepAll: true, alwaysLinkToLastBuild: true, allowMissing: true
            ])

            archiveArtifacts allowEmptyArchive: true, artifacts:
                'reports/**, logs/**, jmeter/results/**/*.jtl, cypress-tests/cypress/screenshots/**'
        }
        success  { echo 'All tests passed.' }
        unstable { echo 'Some tests failed. Open the Extent report for screenshots and details.' }
        failure  { echo 'Pipeline failed. Check the console log.' }
    }
}
