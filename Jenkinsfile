pipeline {
    agent { label 'linux-docker' }
    options {
        timestamps()
        timeout(time: 15, unit: 'MINUTES')
        disableConcurrentBuilds()
    }
    stages {
        stage('Verify and package') {
            steps {
                sh 'mvn -B clean verify'
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/*.xml', allowEmptyResults: true
                }
            }
        }
        stage('Build image') {
            steps {
                script {
                    env.REVISION = sh(script: 'git rev-parse HEAD', returnStdout: true).trim()
                    env.IMAGE = "release-api:${env.REVISION.take(12)}-${env.BUILD_NUMBER}"
                }
                sh 'docker build --build-arg REVISION="$REVISION" -t "$IMAGE" .'
            }
        }
        stage('Smoke-test container') {
            steps {
                sh '''
                    set -eu
                    container=$(docker run --rm -d -p 127.0.0.1::8080 "$IMAGE")
                    trap 'docker rm -f "$container" >/dev/null 2>&1 || true' EXIT
                    addr=$(docker port "$container" 8080/tcp)
                    for attempt in $(seq 1 30); do
                        if curl -fsS --max-time 2 "http://$addr/actuator/health" 2>/dev/null | grep -Eq '"status"[[:space:]]*:[[:space:]]*"UP"'; then
                            if curl -fsS --max-time 2 "http://$addr/api/release" | grep -Fq "$REVISION"; then
                                echo "Healthy container verified for $REVISION"
                                exit 0
                            fi
                            echo "Running container did not report the expected revision" >&2
                            exit 1
                        fi
                        sleep 1
                    done
                    docker logs "$container" >&2 || true
                    echo "Container failed its readiness check" >&2
                    exit 1
                '''
            }
        }
    }
    post {
        success {
            archiveArtifacts artifacts: 'target/release-api.jar', fingerprint: true
        }
        cleanup {
            sh 'if [ -n "${IMAGE:-}" ]; then docker image rm "$IMAGE" >/dev/null 2>&1 || true; fi'
        }
    }
}
