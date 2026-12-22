import ballerina/io as '__jsonschema2;

# A type in a file where the default prefix is taken.
type Taken record {|
    int z;
|};

function print() {
    '__jsonschema2:println("taken");
}
