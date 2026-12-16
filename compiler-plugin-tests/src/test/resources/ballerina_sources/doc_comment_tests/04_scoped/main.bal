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
        |} arg) returns int => arg.a;

# A function out of scope.
#
# + arg - The argument
# + return - The result
function outOfScope(record {|
            # An inline field out of scope
            int b;
        |} arg) returns int => arg.b;
