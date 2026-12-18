import ballerina/time as jsonschema1;
import ballerina/io as 'jsonschema;

# A type in a file where the default prefix is taken.
type Taken record {|
    int z;
|};

function print() {
    'jsonschema:println(jsonschema1:utcNow());
}
