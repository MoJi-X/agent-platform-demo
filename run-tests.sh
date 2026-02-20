#!/bin/bash

echo "=========================================="
echo "Intelligent Agent Platform - Test Runner"
echo "=========================================="
echo

# Function to print colored output
print_success() {
    echo -e "\033[1;32m$1\033[0m"
}

print_error() {
    echo -e "\033[1;31m$1\033[0m"
}

print_warning() {
    echo -e "\033[1;33m$1\033[0m"
}

print_info() {
    echo -e "\033[1;36m$1\033[0m"
}

# Check if Maven is available
if ! command -v mvn &> /dev/null; then
    print_error "❌ Maven is not available in PATH"
    print_warning "To run tests, please install Maven and add it to your PATH"
    print_info "Download Maven: https://maven.apache.org/download.cgi"
    echo
    print_info "Test Structure Summary:"
    echo "========================"
    find . -name "*Test.java" -type f | while read test_file; do
        echo "📁 $test_file"
        # Count test methods in the file
        test_count=$(grep -c "@Test" "$test_file" 2>/dev/null || echo "0")
        echo "   📊 Test methods: $test_count"
    done
    echo
    print_info "Total Test Files: $(find . -name "*Test.java" -type f | wc -l)"
    print_info "Total Test Methods: $(find . -name "*Test.java" -type f -exec grep -c "@Test" {} \; | awk '{sum+=$1} END {print sum+0}')"
    exit 1
fi

print_success "✅ Maven is available: $(mvn --version | head -1)"
echo

# Clean and compile
print_info "🔧 Step 1: Cleaning and compiling..."
mvn clean compile -q
if [ $? -ne 0 ]; then
    print_error "❌ Compilation failed"
    exit 1
fi
print_success "✅ Compilation successful"
echo

# Run tests
print_info "🧪 Step 2: Running tests..."
echo

# Create test report directory
mkdir -p test-reports

# Run tests and capture output
mvn test -q 2>&1 | tee test-reports/test-output.log

# Check test results
if grep -q "BUILD SUCCESS" test-reports/test-output.log; then
    print_success "✅ All tests passed!"

    # Extract test statistics
    total_tests=$(grep -o "Tests run: [0-9]*" test-reports/test-output.log | awk '{sum+=$3} END {print sum}')
    failures=$(grep -o "Failures: [0-9]*" test-reports/test-output.log | awk '{sum+=$2} END {print sum}')
    errors=$(grep -o "Errors: [0-9]*" test-reports/test-output.log | awk '{sum+=$2} END {print sum}')

    echo
    print_info "📊 Test Results Summary:"
    echo "========================"
    print_success "   Total Tests: $total_tests"
    print_success "   Failures: $failures"
    print_success "   Errors: $errors"
    echo

    # Show test report location
    print_info "📋 Test reports available in:"
    print_info "   • HTML Report: target/site/surefire-report.html"
    print_info "   • XML Reports: target/surefire-reports/"
    print_info "   • Console Log: test-reports/test-output.log"

else
    print_error "❌ Some tests failed"
    echo
    print_info "📋 Check the following for details:"
    print_info "   • Console Log: test-reports/test-output.log"
    print_info "   • Test Reports: target/surefire-reports/"
    exit 1
fi

echo
print_success "🎉 Test execution completed successfully!"