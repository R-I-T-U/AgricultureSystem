/**
 * Market Forecast JavaScript
 * Contains custom implementation of Decision Tree algorithm for client-side demonstration
 */

// Simple Decision Tree Regressor Implementation for demonstration
class DecisionTreeRegressor {
    constructor(maxDepth = 3, minSamplesSplit = 2) {
        this.maxDepth = maxDepth;
        this.minSamplesSplit = minSamplesSplit;
        this.tree = null;
    }

    // Calculate Mean Squared Error
    _calculateMSE(y) {
        if (y.length === 0) return 0;
        const mean = y.reduce((a, b) => a + b, 0) / y.length;
        return y.reduce((a, b) => a + Math.pow(b - mean, 2), 0) / y.length;
    }

    // Find the best split for a node
    _findBestSplit(X, y) {
        let bestFeature = null;
        let bestValue = null;
        let bestMSE = Infinity;
        const currentMSE = this._calculateMSE(y);

        // Try each feature
        for (let feature = 0; feature < X[0].length; feature++) {
            // Get unique values for this feature
            const values = [...new Set(X.map(x => x[feature]))].sort((a, b) => a - b);

            // Try midpoints between values as potential splits
            for (let i = 1; i < values.length; i++) {
                const value = (values[i-1] + values[i]) / 2;

                // Split the data
                const leftIndices = X.map((x, idx) => x[feature] <= value ? idx : null).filter(x => x !== null);
                const rightIndices = X.map((x, idx) => x[feature] > value ? idx : null).filter(x => x !== null);

                // Skip if split doesn't actually split the data
                if (leftIndices.length === 0 || rightIndices.length === 0) {
                    continue;
                }

                const yLeft = leftIndices.map(i => y[i]);
                const yRight = rightIndices.map(i => y[i]);

                // Calculate weighted MSE
                const mseLeft = this._calculateMSE(yLeft);
                const mseRight = this._calculateMSE(yRight);
                const weightedMSE = (yLeft.length * mseLeft + yRight.length * mseRight) / y.length;

                // Update best split if this is better
                if (weightedMSE < bestMSE) {
                    bestMSE = weightedMSE;
                    bestFeature = feature;
                    bestValue = value;
                }
            }
        }

        // Only split if it improves MSE
        if (currentMSE - bestMSE < 0.0001 || bestFeature === null) {
            return [null, null, null];
        }

        return [bestFeature, bestValue, bestMSE];
    }

    // Build the tree recursively
    _buildTree(X, y, depth = 0) {
        // Calculate node value (mean of target values)
        const nodeValue = y.reduce((a, b) => a + b, 0) / y.length;

        // Stopping conditions
        if (depth >= this.maxDepth ||
            X.length < this.minSamplesSplit ||
            this._calculateMSE(y) < 0.001 ||
            new Set(y).size === 1) {
            return { value: nodeValue };
        }

        // Find best split
        const [feature, value, mse] = this._findBestSplit(X, y);

        // If no good split found, return leaf node
        if (feature === null) {
            return { value: nodeValue };
        }

        // Split the data
        const leftIndices = X.map((x, idx) => x[feature] <= value ? idx : null).filter(x => x !== null);
        const rightIndices = X.map((x, idx) => x[feature] > value ? idx : null).filter(x => x !== null);

        const XLeft = leftIndices.map(i => X[i]);
        const yLeft = leftIndices.map(i => y[i]);
        const XRight = rightIndices.map(i => X[i]);
        const yRight = rightIndices.map(i => y[i]);

        // Build subtrees
        const left = this._buildTree(XLeft, yLeft, depth + 1);
        const right = this._buildTree(XRight, yRight, depth + 1);

        // Return node
        return {
            feature,
            value,
            nodeValue,
            left,
            right
        };
    }

    // Train the model
    fit(X, y) {
        this.tree = this._buildTree(X, y);
        return this;
    }

    // Predict a single sample
    _predictSample(x, tree) {
        if (!tree.feature) {
            return tree.value;
        }

        if (x[tree.feature] <= tree.value) {
            return this._predictSample(x, tree.left);
        } else {
            return this._predictSample(x, tree.right);
        }
    }

    // Predict multiple samples
    predict(X) {
        if (!this.tree) {
            throw new Error('Model not trained yet');
        }

        return X.map(x => this._predictSample(x, this.tree));
    }

    // Get the tree structure for visualization
    getTree() {
        return this.tree;
    }
}

// Function to visualize the decision tree
function visualizeTree(tree, featureNames, container) {
    if (!tree) return;

    // Clear container
    container.innerHTML = '';

    // Create SVG element
    const svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
    svg.setAttribute('width', '100%');
    svg.setAttribute('height', '400');
    container.appendChild(svg);

    // Calculate tree dimensions
    const treeDepth = getTreeDepth(tree);
    const treeWidth = Math.pow(2, treeDepth) - 1;

    // Set SVG viewBox
    svg.setAttribute('viewBox', `0 0 ${treeWidth * 120} ${treeDepth * 100}`);

    // Draw the tree recursively
    drawNode(svg, tree, treeWidth * 60, 50, treeWidth * 30, featureNames);
}

// Helper function to get tree depth
function getTreeDepth(node) {
    if (!node.feature) {
        return 1;
    }

    const leftDepth = getTreeDepth(node.left);
    const rightDepth = getTreeDepth(node.right);

    return Math.max(leftDepth, rightDepth) + 1;
}

// Helper function to draw a node
function drawNode(svg, node, x, y, xOffset, featureNames) {
    // Create node circle
    const circle = document.createElementNS('http://www.w3.org/2000/svg', 'circle');
    circle.setAttribute('cx', x);
    circle.setAttribute('cy', y);
    circle.setAttribute('r', 30);
    circle.setAttribute('fill', node.feature ? '#4caf50' : '#ff9800');
    circle.setAttribute('stroke', '#333');
    circle.setAttribute('stroke-width', '2');
    svg.appendChild(circle);

    // Create node text
    const text = document.createElementNS('http://www.w3.org/2000/svg', 'text');
    text.setAttribute('x', x);
    text.setAttribute('y', y);
    text.setAttribute('text-anchor', 'middle');
    text.setAttribute('dominant-baseline', 'middle');
    text.setAttribute('fill', 'white');
    text.setAttribute('font-size', '12');

    if (node.feature) {
        text.textContent = `${featureNames[node.feature]}`;

        // Add threshold text
        const thresholdText = document.createElementNS('http://www.w3.org/2000/svg', 'text');
        thresholdText.setAttribute('x', x);
        thresholdText.setAttribute('y', y + 15);
        thresholdText.setAttribute('text-anchor', 'middle');
        thresholdText.setAttribute('dominant-baseline', 'middle');
        thresholdText.setAttribute('fill', 'white');
        // thresholdText.setAttribute('  'middle');
        thresholdText.setAttribute('fill', 'white');
        thresholdText.setAttribute('font-size', '10');
        thresholdText.textContent = `≤ ${node.value.toFixed(2)}`;
        svg.appendChild(thresholdText);

        // Draw connections to children
        if (node.left) {
            // Draw line to left child
            const leftLine = document.createElementNS('http://www.w3.org/2000/svg', 'line');
            leftLine.setAttribute('x1', x);
            leftLine.setAttribute('y1', y + 30);
            leftLine.setAttribute('x2', x - xOffset);
            leftLine.setAttribute('y2', y + 70);
            leftLine.setAttribute('stroke', '#333');
            leftLine.setAttribute('stroke-width', '2');
            svg.appendChild(leftLine);

            // Add "Yes" text
            const yesText = document.createElementNS('http://www.w3.org/2000/svg', 'text');
            yesText.setAttribute('x', x - xOffset/4);
            yesText.setAttribute('y', y + 40);
            yesText.setAttribute('text-anchor', 'middle');
            yesText.setAttribute('fill', '#333');
            yesText.setAttribute('font-size', '12');
            yesText.textContent = 'Yes';
            svg.appendChild(yesText);

            // Draw left subtree
            drawNode(svg, node.left, x - xOffset, y + 100, xOffset / 2, featureNames);
        }

        if (node.right) {
            // Draw line to right child
            const rightLine = document.createElementNS('http://www.w3.org/2000/svg', 'line');
            rightLine.setAttribute('x1', x);
            rightLine.setAttribute('y1', y + 30);
            rightLine.setAttribute('x2', x + xOffset);
            rightLine.setAttribute('y2', y + 70);
            rightLine.setAttribute('stroke', '#333');
            rightLine.setAttribute('stroke-width', '2');
            svg.appendChild(rightLine);

            // Add "No" text
            const noText = document.createElementNS('http://www.w3.org/2000/svg', 'text');
            noText.setAttribute('x', x + xOffset/4);
            noText.setAttribute('y', y + 40);
            noText.setAttribute('text-anchor', 'middle');
            noText.setAttribute('fill', '#333');
            noText.setAttribute('font-size', '12');
            noText.textContent = 'No';
            svg.appendChild(noText);

            // Draw right subtree
            drawNode(svg, node.right, x + xOffset, y + 100, xOffset / 2, featureNames);
        }
    } else {
        text.textContent = `${node.value.toFixed(2)}`;
    }

    svg.appendChild(text);
}

// Sample data for demonstration
const sampleData = {
    features: [
        [1, 15, 10, 75, 5000, 0.85, 110, 55, 50], // January
        [2, 25, 12, 70, 5500, 0.80, 112, 56, 51], // February
        [3, 35, 16, 60, 6000, 0.75, 115, 54, 52], // March
        [4, 60, 19, 55, 5800, 0.70, 118, 52, 53], // April
        [5, 120, 21, 65, 5200, 0.65, 120, 50, 54], // May
        [6, 250, 23, 75, 4800, 0.60, 122, 48, 55], // June
        [7, 375, 24, 85, 4500, 0.65, 125, 49, 56], // July
        [8, 325, 24, 85, 4700, 0.70, 128, 50, 57], // August
        [9, 200, 23, 80, 5000, 0.75, 130, 52, 58], // September
        [10, 75, 20, 75, 5300, 0.80, 132, 54, 59], // October
        [11, 15, 16, 75, 5600, 0.85, 135, 56, 60], // November
        [12, 10, 12, 75, 5800, 0.90, 138, 58, 61]  // December
    ],
    prices: [55, 54, 52, 50, 48, 47, 49, 51, 53, 55, 57, 59]
};

// Feature names for visualization
const featureNames = [
    'Month',
    'Rainfall',
    'Temperature',
    'Humidity',
    'Production',
    'Demand',
    'Fuel Price',
    'Prev Month',
    'Prev Year'
];

// Function to demonstrate the decision tree algorithm
function demonstrateDecisionTree() {
    // Get the container
    const container = document.getElementById('treeVisualization');
    if (!container) return;

    // Create and train the model
    const model = new DecisionTreeRegressor(3, 2);
    model.fit(sampleData.features, sampleData.prices);

    // Visualize the tree
    visualizeTree(model.getTree(), featureNames, container);

    // Make predictions for next 6 months
    const nextMonths = [];
    const lastMonth = sampleData.features[sampleData.features.length - 1];

    for (let i = 1; i <= 6; i++) {
        const month = (lastMonth[0] + i) % 12 || 12; // Wrap around to 1-12
        const features = [...sampleData.features.find(f => f[0] === month)];

        // Adjust some features for the future
        features[6] = lastMonth[6] + i * 2; // Fuel price increases
        features[7] = i === 1 ? lastMonth[7] : nextMonths[i-2].price; // Previous month price

        const prediction = model.predict([features])[0];

        nextMonths.push({
            month: getMonthName(month),
            price: prediction
        });
    }

    // Display predictions
    const predictionsContainer = document.getElementById('samplePredictions');
    if (predictionsContainer) {
        predictionsContainer.innerHTML = '';

        const table = document.createElement('table');
        table.className = 'predictions-table';

        // Create header
        const thead = document.createElement('thead');
        const headerRow = document.createElement('tr');
        headerRow.innerHTML = '<th>Month</th><th>Predicted Price (NPR/kg)</th>';
        thead.appendChild(headerRow);
        table.appendChild(thead);

        // Create body
        const tbody = document.createElement('tbody');
        nextMonths.forEach(prediction => {
            const row = document.createElement('tr');
            row.innerHTML = `
                <td>${prediction.month}</td>
                <td>NPR ${prediction.price.toFixed(2)}</td>
            `;
            tbody.appendChild(row);
        });
        table.appendChild(tbody);

        predictionsContainer.appendChild(table);
    }
}

// Helper function to get month name
function getMonthName(monthNumber) {
    const months = [
        'January', 'February', 'March', 'April', 'May', 'June',
        'July', 'August', 'September', 'October', 'November', 'December'
    ];
    return months[monthNumber - 1];
}

// Initialize when page loads
document.addEventListener('DOMContentLoaded', function() {
    // Demonstrate decision tree
    demonstrateDecisionTree();
});