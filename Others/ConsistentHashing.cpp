#include <iostream>
#include <map>
#include <vector>
#include <string>
#include <sstream>
#include <iomanip>
#include <openssl/md5.h>

using namespace std;

class ConsistentHashing {
    int virtualNodes;
    map<unsigned int, string> hashRing; // hash → real node

public:
    ConsistentHashing(int vNodes = 100) {
        virtualNodes = vNodes;
    }

    // Generate 32-bit hash from string using MD5
    unsigned int getHash(const string& key) {
        unsigned char result[MD5_DIGEST_LENGTH];
        MD5((unsigned char*)key.c_str(), key.size(), result);

        unsigned int hash = 0;
        for (int i = 0; i < 4; ++i) {
            hash = (hash << 8) | result[i];
        }
        return hash;
    }

    // Add a real node with virtual nodes
    void addNode(const string& nodeId) {
        for (int i = 0; i < virtualNodes; ++i) {
            string vnode = nodeId + "#VN" + to_string(i);
            unsigned int hash = getHash(vnode);
            hashRing[hash] = nodeId;
        }
        cout << "Added node: " << nodeId << endl;
    }

    // Remove a node
    void removeNode(const string& nodeId) {
        for (int i = 0; i < virtualNodes; ++i) {
            string vnode = nodeId + "#VN" + to_string(i);
            unsigned int hash = getHash(vnode);
            hashRing.erase(hash);
        }
        cout << "Removed node: " << nodeId << endl;
    }

    // Get the node responsible for a given key
    string getNode(const string& key) {
        if (hashRing.empty()) return "";

        unsigned int hash = getHash(key);
        auto it = hashRing.lower_bound(hash);

        if (it == hashRing.end()) {
            return hashRing.begin()->second;
        }

        return it->second;
    }

    // Debug: print hash ring
    void printHashRing() {
        cout << "\nHash Ring State:\n";
        for (auto& [hash, node] : hashRing) {
            cout << hash << " → " << node << endl;
        }
    }
};

int main() {
    ConsistentHashing ch(10); // use 10 virtual nodes per real node

    ch.addNode("NodeA");
    ch.addNode("NodeB");
    ch.addNode("NodeC");

    vector<string> keys = { "apple", "banana", "mango", "grapes", "pineapple", "avocado" };

    cout << "\nKey to Node Mapping:\n";
    for (auto& key : keys) {
        cout << key << " → " << ch.getNode(key) << endl;
    }

    ch.printHashRing();

    ch.removeNode("NodeB");

    cout << "\nAfter removing NodeB:\n";
    for (auto& key : keys) {
        cout << key << " → " << ch.getNode(key) << endl;
    }

    return 0;
}
