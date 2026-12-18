# A type in scope.
type Included record {|
    # A field in scope
    int x;
|};

# A type out of scope.
type Excluded record {|
    # A field out of scope
    int y;
|};

# A function in scope.
#
# + arg - The argument
# + return - The result
function inScope(record {|
            # An inline field in scope
            int a;
        |} arg) returns int {
    record {|
        # Local detail
        int value = 7;
    |} localValue = {value: arg.a};
    return localValue.value;
}

class Helper {
    function inScope(record {|
            # Same name in a class
            int value;
        |} arg) returns int => arg.value;
}

function invoke(function (int) returns int callback) returns int => callback(1);

# A function out of scope.
#
# + arg - The argument
# + return - The result
function outOfScope(record {|
            # An inline field out of scope
            int b;
        |} arg) returns int => arg.b;
